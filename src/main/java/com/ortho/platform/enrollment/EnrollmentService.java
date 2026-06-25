package com.ortho.platform.enrollment;

import com.ortho.platform.common.enums.AccessType;
import com.ortho.platform.common.enums.EnrollableType;
import com.ortho.platform.common.enums.EnrollmentStatus;
import com.ortho.platform.common.enums.PaymentStatus;
import com.ortho.platform.common.exception.ConflictException;
import com.ortho.platform.course.Course;
import com.ortho.platform.course.CourseService;
import com.ortho.platform.enrollment.dto.EnrollRequest;
import com.ortho.platform.enrollment.dto.EnrollmentDto;
import com.ortho.platform.formation.Formation;
import com.ortho.platform.formation.FormationService;
import com.ortho.platform.formation.FormationSession;
import com.ortho.platform.payment.Payment;
import com.ortho.platform.payment.PaymentRepository;
import com.ortho.platform.security.CurrentUserProvider;
import com.ortho.platform.user.User;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final PaymentRepository paymentRepository;
    private final CourseService courseService;
    private final FormationService formationService;
    private final CurrentUserProvider currentUserProvider;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            PaymentRepository paymentRepository,
            CourseService courseService,
            FormationService formationService,
            CurrentUserProvider currentUserProvider) {
        this.enrollmentRepository = enrollmentRepository;
        this.paymentRepository = paymentRepository;
        this.courseService = courseService;
        this.formationService = formationService;
        this.currentUserProvider = currentUserProvider;
    }

    /**
     * Enrolls the current user into a course or session.
     *
     * <p>Strictly transactional: free/public targets become ACTIVE immediately; paid targets create
     * a PENDING enrollment together with its Payment record in the same transaction, so any failure
     * rolls both back and never leaves an orphaned enrollment or payment.
     */
    @Transactional
    public EnrollmentDto enroll(EnrollRequest request) {
        User user = currentUserProvider.currentUser();
        Target target = resolveTarget(request);

        if (enrollmentRepository.existsByUserIdAndEnrollableTypeAndEnrollableId(
                user.getId(), target.type(), target.publicId())) {
            throw new ConflictException("Already enrolled in this " + target.type());
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setUser(user);
        enrollment.setEnrollableType(target.type());
        enrollment.setEnrollableId(target.publicId());

        boolean free =
                target.accessType() == AccessType.PUBLIC
                        || target.price() == null
                        || target.price().compareTo(BigDecimal.ZERO) <= 0;

        if (free) {
            enrollment.setStatus(EnrollmentStatus.ACTIVE);
            enrollment.setEnrolledAt(LocalDateTime.now());
            enrollmentRepository.save(enrollment);
            return EnrollmentMapper.toDto(enrollment, null, null);
        }

        // Paid path — enrollment stays PENDING until payment confirmation (Stripe webhook).
        enrollment.setStatus(EnrollmentStatus.PENDING);
        enrollmentRepository.save(enrollment);

        Payment payment = new Payment();
        payment.setEnrollment(enrollment);
        payment.setUser(user);
        payment.setAmount(target.price());
        payment.setCurrency(target.currency() != null ? target.currency() : "USD");
        payment.setStatus(PaymentStatus.REQUIRES_PAYMENT);
        // A real StripeService.createPaymentIntent(...) would run here and set the intent id +
        // client secret. Stubbed for this phase; the transaction boundary is what matters.
        payment.setStripePaymentIntentId("pi_stub_" + enrollment.getPublicId());
        paymentRepository.save(payment);

        String clientSecret = payment.getStripePaymentIntentId() + "_secret_stub";
        return EnrollmentMapper.toDto(enrollment, payment, clientSecret);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> listMine() {
        User user = currentUserProvider.currentUser();
        return enrollmentRepository.findAllByUserId(user.getId()).stream()
                .map(
                        e ->
                                EnrollmentMapper.toDto(
                                        e,
                                        paymentRepository.findByEnrollmentId(e.getId()).orElse(null),
                                        null))
                .toList();
    }

    private Target resolveTarget(EnrollRequest request) {
        if (request.targetType() == EnrollableType.COURSE) {
            Course course = courseService.findByPublicId(request.targetId());
            return new Target(
                    EnrollableType.COURSE,
                    course.getPublicId(),
                    course.getAccessType(),
                    course.getPrice(),
                    course.getCurrency());
        }
        FormationSession session = formationService.findSession(request.targetId());
        Formation formation = session.getFormation();
        return new Target(
                EnrollableType.SESSION,
                session.getPublicId(),
                formation.getAccessType(),
                formation.getBasePrice(),
                formation.getCurrency());
    }

    private record Target(
            EnrollableType type,
            java.util.UUID publicId,
            AccessType accessType,
            BigDecimal price,
            String currency) {}
}
