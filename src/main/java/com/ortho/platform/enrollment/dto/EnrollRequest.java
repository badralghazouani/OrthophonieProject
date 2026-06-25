package com.ortho.platform.enrollment.dto;

import com.ortho.platform.common.enums.EnrollableType;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record EnrollRequest(@NotNull EnrollableType targetType, @NotNull UUID targetId) {}
