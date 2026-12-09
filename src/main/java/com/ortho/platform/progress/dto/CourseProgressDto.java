package com.ortho.platform.progress.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/** Aggregated progress of one user on one course. */
public record CourseProgressDto(
        UUID courseId,
        String courseTitle,
        String thumbnailUrl,
        int totalLessons,
        int completedLessons,
        int percent,
        boolean completed,
        UUID nextLessonId,
        LocalDateTime lastActivityAt) {}
