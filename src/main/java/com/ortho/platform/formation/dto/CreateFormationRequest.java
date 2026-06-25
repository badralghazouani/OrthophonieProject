package com.ortho.platform.formation.dto;

import com.ortho.platform.common.enums.AccessType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateFormationRequest(
        @NotBlank String title,
        String description,
        @NotNull AccessType accessType,
        @PositiveOrZero BigDecimal basePrice,
        String currency) {}
