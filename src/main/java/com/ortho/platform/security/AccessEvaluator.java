package com.ortho.platform.security;

import com.ortho.platform.common.enums.AccessType;
import com.ortho.platform.common.enums.EnrollableType;
import com.ortho.platform.common.enums.EnrollmentStatus;
import com.ortho.platform.content.ContentRepository;
import com.ortho.platform.content.CourseContent;
import com.ortho.platform.course.Course;
import com.ortho.platform.enrollment.EnrollmentRepository;
import com.ortho.platform.formation.FormationSession;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Centralized content-access policy, referenced as {@code @access} from {@code @PreAuthorize}
 * expressions. This is the single place that decides whether a caller may stream a piece of
 * content, keeping the gating logic out of controllers and services.
 */
@Component("access")
public class AccessEvaluator {

    private final ContentRepository contentRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AccessEvaluator(
            ContentRepository contentRepository, EnrollmentRepository enrollmentRepository) {
        this.contentRepository = contentRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional(readOnly = true)
    public boolean canViewContent(UUID contentPublicId, Authentication authentication) {
        CourseContent content = contentRepository.findByPublicId(contentPublicId).orElse(null);
        return content != null && canViewContent(content, authentication);
    }

    /** Same policy as {@link #canViewContent(UUID, Authentication)} for an already-loaded item. */
    @Transactional(readOnly = true)
    public boolean canViewContent(CourseContent content, Authentication authentication) {
        // Public content is open to anyone (including unauthenticated catalog browsers).
        if (content.getAccessType() == AccessType.PUBLIC) {
            return true;
        }

        if (authentication == null
                || !(authentication.getPrincipal() instanceof AppUserPrincipal principal)) {
            return false;
        }

        // Admins and the owning instructor bypass enrollment and drip gating.
        if (hasRole(authentication, "ROLE_ADMIN") || isOwningInstructor(content, principal)) {
            return true;
        }

        // Drip: not-yet-released content is hidden even from enrolled members.
        if (content.getPublishAt() != null && content.getPublishAt().isAfter(LocalDateTime.now())) {
            return false;
        }

        EnrollableType type;
        UUID targetId;
        if (content.getCourse() != null) {
            type = EnrollableType.COURSE;
            targetId = content.getCourse().getPublicId();
        } else if (content.getSession() != null) {
            type = EnrollableType.SESSION;
            targetId = content.getSession().getPublicId();
        } else {
            return false;
        }

        return enrollmentRepository.existsByUserIdAndEnrollableTypeAndEnrollableIdAndStatus(
                principal.getId(), type, targetId, EnrollmentStatus.ACTIVE);
    }

    /** True for admins and the course's own instructor (they see unpublished/locked material). */
    public boolean canManageCourse(Course course, Authentication authentication) {
        if (authentication == null
                || !(authentication.getPrincipal() instanceof AppUserPrincipal principal)) {
            return false;
        }
        return hasRole(authentication, "ROLE_ADMIN")
                || course.getInstructor().getPublicId().equals(principal.getPublicId());
    }

    private boolean isOwningInstructor(CourseContent content, AppUserPrincipal principal) {
        Course course = content.getCourse();
        if (course != null) {
            return course.getInstructor().getPublicId().equals(principal.getPublicId());
        }
        FormationSession session = content.getSession();
        if (session != null) {
            return session
                    .getFormation()
                    .getInstructor()
                    .getPublicId()
                    .equals(principal.getPublicId());
        }
        return false;
    }

    private boolean hasRole(Authentication authentication, String role) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (authority.getAuthority().equals(role)) {
                return true;
            }
        }
        return false;
    }
}
