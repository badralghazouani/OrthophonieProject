package com.ortho.platform.course;

import com.ortho.platform.course.dto.CourseDto;

public final class CourseMapper {

    private CourseMapper() {}

    public static CourseDto toDto(Course course) {
        return new CourseDto(
                course.getPublicId(),
                course.getTitle(),
                course.getSlug(),
                course.getDescription(),
                course.getAccessType(),
                course.getPrice(),
                course.getCurrency(),
                course.getThumbnailUrl(),
                course.isPublished(),
                course.getInstructor().getPublicId());
    }
}
