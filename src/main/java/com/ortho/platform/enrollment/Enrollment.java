package com.ortho.platform.enrollment;

import com.ortho.platform.common.BaseEntity;
import com.ortho.platform.common.enums.EnrollableType;
import com.ortho.platform.common.enums.EnrollmentStatus;
import com.ortho.platform.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A user's enrollment into either a {@link com.ortho.platform.course.Course} or a
 * {@link com.ortho.platform.formation.FormationSession}, identified polymorphically by the target's
 * public id. An ACTIVE enrollment is what gates access to private content.
 */
@Entity
@Table(
        name = "enrollments",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uq_enrollment_user_target",
                        columnNames = {"user_id", "enrollable_type", "enrollable_id"}))
public class Enrollment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "enrollable_type", nullable = false, length = 16)
    private EnrollableType enrollableType;

    @Column(name = "enrollable_id", nullable = false)
    private UUID enrollableId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private EnrollmentStatus status = EnrollmentStatus.PENDING;

    @Column(name = "enrolled_at")
    private LocalDateTime enrolledAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public EnrollableType getEnrollableType() {
        return enrollableType;
    }

    public void setEnrollableType(EnrollableType enrollableType) {
        this.enrollableType = enrollableType;
    }

    public UUID getEnrollableId() {
        return enrollableId;
    }

    public void setEnrollableId(UUID enrollableId) {
        this.enrollableId = enrollableId;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }

    public void setEnrolledAt(LocalDateTime enrolledAt) {
        this.enrolledAt = enrolledAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
