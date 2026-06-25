package com.ortho.platform.enrollment;

import com.ortho.platform.enrollment.dto.EnrollmentDto;
import com.ortho.platform.payment.Payment;

public final class EnrollmentMapper {

    private EnrollmentMapper() {}

    public static EnrollmentDto toDto(Enrollment enrollment, Payment payment, String clientSecret) {
        EnrollmentDto.PaymentInfo paymentInfo = null;
        if (payment != null) {
            paymentInfo =
                    new EnrollmentDto.PaymentInfo(
                            payment.getPublicId(),
                            payment.getStatus().name(),
                            payment.getAmount(),
                            payment.getCurrency(),
                            clientSecret);
        }
        return new EnrollmentDto(
                enrollment.getPublicId(),
                enrollment.getEnrollableType(),
                enrollment.getEnrollableId(),
                enrollment.getStatus(),
                enrollment.getEnrolledAt(),
                enrollment.getExpiresAt(),
                paymentInfo);
    }
}
