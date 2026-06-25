package com.ortho.platform.enrollment.dto;

import com.ortho.platform.common.enums.EnrollableType;
import com.ortho.platform.common.enums.EnrollmentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Result of an enrollment attempt. For paid items the enrollment is PENDING and {@code payment}
 * carries the amount due plus a client secret the frontend uses to complete payment.
 */
public record EnrollmentDto(
        UUID id,
        EnrollableType targetType,
        UUID targetId,
        EnrollmentStatus status,
        LocalDateTime enrolledAt,
        LocalDateTime expiresAt,
        PaymentInfo payment) {

    public record PaymentInfo(
            UUID id, String status, BigDecimal amount, String currency, String clientSecret) {}
}
