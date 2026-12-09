package com.ortho.platform.content.dto;

import com.ortho.platform.common.enums.AccessType;
import com.ortho.platform.common.enums.ContentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;

public record CreateContentRequest(
        @NotBlank String title,
        String description,
        @NotNull ContentType contentType,
        @PositiveOrZero int sequenceOrder,
        /** Opaque asset reference at the video provider (required for VIDEO content). */
        String videoReferenceId,
        Integer durationSeconds,
        @NotNull AccessType accessType,
        LocalDateTime publishAt) {}
