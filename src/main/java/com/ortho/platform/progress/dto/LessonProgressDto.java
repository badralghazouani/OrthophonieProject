package com.ortho.platform.progress.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/** Result of updating a lesson's progress, with the refreshed course-level aggregate. */
public record LessonProgressDto(
        UUID lessonId,
        boolean completed,
        LocalDateTime completedAt,
        Integer lastPositionSeconds,
        CourseProgressDto course) {}
