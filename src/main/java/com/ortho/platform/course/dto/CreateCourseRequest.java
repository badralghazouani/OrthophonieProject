package com.ortho.platform.course.dto;

import com.ortho.platform.common.enums.AccessType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateCourseRequest(
        @NotBlank String title,
        @NotBlank String slug,
        String description,
        @NotNull AccessType accessType,
        @PositiveOrZero BigDecimal price,
        String currency,
        String thumbnailUrl) {}
