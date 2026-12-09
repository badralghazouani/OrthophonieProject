package com.ortho.platform.progress.dto;

import com.ortho.platform.common.enums.AccessType;
import com.ortho.platform.common.enums.ContentType;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A lesson as shown in the course playlist, enriched for the current viewer: whether they may open
 * it ({@code accessible}) and whether they have already watched/completed it.
 */
public record LessonDto(
        UUID id,
        String title,
        String description,
        ContentType contentType,
        int sequenceOrder,
        Integer durationSeconds,
        AccessType accessType,
        LocalDateTime publishAt,
        boolean released,
        boolean accessible,
        boolean completed,
        LocalDateTime completedAt,
        Integer lastPositionSeconds) {}
