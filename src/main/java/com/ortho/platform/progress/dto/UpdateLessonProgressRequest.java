package com.ortho.platform.progress.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateLessonProgressRequest(
        @NotNull Boolean completed, @PositiveOrZero Integer lastPositionSeconds) {}
