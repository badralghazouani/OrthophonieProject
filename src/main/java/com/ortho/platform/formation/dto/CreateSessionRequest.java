package com.ortho.platform.formation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record CreateSessionRequest(
        @NotBlank String name,
        LocalDateTime startDate,
        LocalDateTime endDate,
        @Positive Integer capacity) {}
