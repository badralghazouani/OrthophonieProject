package com.ortho.platform.course;

import com.ortho.platform.common.exception.ConflictException;
import com.ortho.platform.common.exception.NotFoundException;
import com.ortho.platform.course.dto.CourseDto;
import com.ortho.platform.course.dto.CreateCourseRequest;
import com.ortho.platform.security.CurrentUserProvider;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CurrentUserProvider currentUserProvider;

    public CourseService(
            CourseRepository courseRepository, CurrentUserProvider currentUserProvider) {
        this.courseRepository = courseRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<CourseDto> listPublished() {
        return courseRepository.findAllByPublishedTrue().stream().map(CourseMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CourseDto get(UUID publicId) {
        return CourseMapper.toDto(findByPublicId(publicId));
    }

    @Transactional
    public CourseDto create(CreateCourseRequest request) {
        if (courseRepository.existsBySlug(request.slug())) {
            throw new ConflictException("Slug already in use: " + request.slug());
        }
        Course course = new Course();
        course.setTitle(request.title());
        course.setSlug(request.slug());
        course.setDescription(request.description());
        course.setAccessType(request.accessType());
        course.setPrice(request.price());
        course.setCurrency(request.currency());
        course.setThumbnailUrl(request.thumbnailUrl());
        course.setInstructor(currentUserProvider.currentUser());
        return CourseMapper.toDto(courseRepository.save(course));
    }

    @Transactional
    public CourseDto setPublished(UUID publicId, boolean published) {
        Course course = findByPublicId(publicId);
        course.setPublished(published);
        return CourseMapper.toDto(course);
    }

    public Course findByPublicId(UUID publicId) {
        return courseRepository
                .findByPublicId(publicId)
                .orElseThrow(() -> new NotFoundException("Course not found: " + publicId));
    }
}
