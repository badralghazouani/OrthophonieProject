package com.ortho.platform.content.dto;

import com.ortho.platform.common.enums.AccessType;
import com.ortho.platform.common.enums.ContentType;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Public view of a content item. Deliberately omits {@code videoReferenceId}: clients receive a
 * playback token from the dedicated endpoint, never the raw provider reference.
 */
public record ContentDto(
        UUID id,
        String title,
        String description,
        ContentType contentType,
        int sequenceOrder,
        Integer durationSeconds,
        AccessType accessType,
        LocalDateTime publishAt,
        boolean released) {}
