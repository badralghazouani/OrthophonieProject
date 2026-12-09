package com.ortho.platform.content;

import com.ortho.platform.content.dto.ContentDto;
import java.time.LocalDateTime;

public final class ContentMapper {

    private ContentMapper() {}

    public static ContentDto toDto(CourseContent content) {
        boolean released =
                content.getPublishAt() == null
                        || !content.getPublishAt().isAfter(LocalDateTime.now());
        return new ContentDto(
                content.getPublicId(),
                content.getTitle(),
                content.getDescription(),
                content.getContentType(),
                content.getSequenceOrder(),
                content.getDurationSeconds(),
                content.getAccessType(),
                content.getPublishAt(),
                released);
    }
}
