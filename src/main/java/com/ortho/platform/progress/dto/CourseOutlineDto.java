package com.ortho.platform.progress.dto;

import com.ortho.platform.common.enums.EnrollmentStatus;
import com.ortho.platform.course.dto.CourseDto;
import java.util.List;

/**
 * Everything the course page ("playlist" view) needs in one call: the course, its ordered lessons,
 * and — for an authenticated viewer — their enrollment status and progress ({@code null} otherwise).
 */
public record CourseOutlineDto(
        CourseDto course,
        boolean enrolled,
        EnrollmentStatus enrollmentStatus,
        List<LessonDto> lessons,
        CourseProgressDto progress) {}
