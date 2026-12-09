package com.ortho.platform.progress;

import com.ortho.platform.common.enums.EnrollableType;
import com.ortho.platform.common.enums.EnrollmentStatus;
import com.ortho.platform.common.exception.BadRequestException;
import com.ortho.platform.common.exception.ForbiddenException;
import com.ortho.platform.common.exception.NotFoundException;
import com.ortho.platform.content.ContentRepository;
import com.ortho.platform.content.ContentService;
import com.ortho.platform.content.CourseContent;
import com.ortho.platform.course.Course;
import com.ortho.platform.course.CourseMapper;
import com.ortho.platform.course.CourseService;
import com.ortho.platform.enrollment.Enrollment;
import com.ortho.platform.enrollment.EnrollmentRepository;
import com.ortho.platform.progress.dto.CourseOutlineDto;
import com.ortho.platform.progress.dto.CourseProgressDto;
import com.ortho.platform.progress.dto.LessonDto;
import com.ortho.platform.progress.dto.LessonProgressDto;
import com.ortho.platform.progress.dto.UpdateLessonProgressRequest;
import com.ortho.platform.security.AccessEvaluator;
import com.ortho.platform.security.AppUserPrincipal;
import com.ortho.platform.security.CurrentUserProvider;
import com.ortho.platform.user.User;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Course "playlist" view and per-user lesson progress.
 *
 * <p>A course is completed for a user once every one of its lessons is marked completed. Progress
 * can only be recorded on lessons the user is allowed to view (same policy as playback).
 */
@Service
public class ProgressService {

    private final ContentProgressRepository progressRepository;
    private final ContentRepository contentRepository;
    private final ContentService contentService;
    private final CourseService courseService;
    private final EnrollmentRepository enrollmentRepository;
    private final AccessEvaluator accessEvaluator;
    private final CurrentUserProvider currentUserProvider;

    public ProgressService(
            ContentProgressRepository progressRepository,
            ContentRepository contentRepository,
            ContentService contentService,
            CourseService courseService,
            EnrollmentRepository enrollmentRepository,
            AccessEvaluator accessEvaluator,
            CurrentUserProvider currentUserProvider) {
        this.progressRepository = progressRepository;
        this.contentRepository = contentRepository;
        this.contentService = contentService;
        this.courseService = courseService;
        this.enrollmentRepository = enrollmentRepository;
        this.accessEvaluator = accessEvaluator;
        this.currentUserProvider = currentUserProvider;
    }

    /** Course page data. Works anonymously (no progress, nothing private accessible). */
    @Transactional(readOnly = true)
    public CourseOutlineDto outline(UUID coursePublicId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Course course = courseService.findByPublicId(coursePublicId);
        if (!course.isPublished() && !accessEvaluator.canManageCourse(course, auth)) {
            throw new NotFoundException("Course not found: " + coursePublicId);
        }

        List<CourseContent> lessons =
                contentRepository.findAllByCourseIdOrderBySequenceOrderAsc(course.getId());
        Long userId = principal(auth) != null ? principal(auth).getId() : null;

        Map<Long, ContentProgress> progressByContent =
                userId == null
                        ? Map.of()
                        : progressRepository
                                .findAllByUserIdAndContentCourseId(userId, course.getId())
                                .stream()
                                .collect(
                                        Collectors.toMap(
                                                p -> p.getContent().getId(), Function.identity()));

        EnrollmentStatus enrollmentStatus =
                userId == null
                        ? null
                        : enrollmentRepository
                                .findByUserIdAndEnrollableTypeAndEnrollableId(
                                        userId, EnrollableType.COURSE, course.getPublicId())
                                .map(Enrollment::getStatus)
                                .orElse(null);

        LocalDateTime now = LocalDateTime.now();
        List<LessonDto> lessonDtos =
                lessons.stream()
                        .map(
                                c -> {
                                    ContentProgress p = progressByContent.get(c.getId());
                                    boolean released =
                                            c.getPublishAt() == null
                                                    || !c.getPublishAt().isAfter(now);
                                    return new LessonDto(
                                            c.getPublicId(),
                                            c.getTitle(),
                                            c.getDescription(),
                                            c.getContentType(),
                                            c.getSequenceOrder(),
                                            c.getDurationSeconds(),
                                            c.getAccessType(),
                                            c.getPublishAt(),
                                            released,
                                            accessEvaluator.canViewContent(c, auth),
                                            p != null && p.isCompleted(),
                                            p != null ? p.getCompletedAt() : null,
                                            p != null ? p.getLastPositionSeconds() : null);
                                })
                        .toList();

        CourseProgressDto progress =
                userId == null ? null : aggregate(course, lessons, progressByContent);
        return new CourseOutlineDto(
                CourseMapper.toDto(course),
                enrollmentStatus == EnrollmentStatus.ACTIVE,
                enrollmentStatus,
                lessonDtos,
                progress);
    }

    /** Marks a lesson watched/unwatched and/or stores the resume position. */
    @Transactional
    public LessonProgressDto updateLesson(UUID contentPublicId, UpdateLessonProgressRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CourseContent content = contentService.findByPublicId(contentPublicId);
        Course course = content.getCourse();
        if (course == null) {
            throw new BadRequestException("Progress is only tracked for course lessons");
        }
        if (!accessEvaluator.canViewContent(content, auth)) {
            throw new ForbiddenException("You do not have access to this lesson");
        }

        User user = currentUserProvider.currentUser();
        ContentProgress progress =
                progressRepository
                        .findByUserIdAndContentId(user.getId(), content.getId())
                        .orElseGet(
                                () -> {
                                    ContentProgress p = new ContentProgress();
                                    p.setUser(user);
                                    p.setContent(content);
                                    return p;
                                });

        boolean completed = Boolean.TRUE.equals(request.completed());
        if (completed && !progress.isCompleted()) {
            progress.setCompletedAt(LocalDateTime.now());
        } else if (!completed) {
            progress.setCompletedAt(null);
        }
        progress.setCompleted(completed);
        if (request.lastPositionSeconds() != null) {
            progress.setLastPositionSeconds(request.lastPositionSeconds());
        }
        progress = progressRepository.saveAndFlush(progress);

        return new LessonProgressDto(
                content.getPublicId(),
                progress.isCompleted(),
                progress.getCompletedAt(),
                progress.getLastPositionSeconds(),
                courseProgress(course, user.getId()));
    }

    /** Progress for every course the current user is actively enrolled in. */
    @Transactional(readOnly = true)
    public List<CourseProgressDto> myCourses() {
        User user = currentUserProvider.currentUser();
        return enrollmentRepository
                .findAllByUserIdAndEnrollableTypeAndStatus(
                        user.getId(), EnrollableType.COURSE, EnrollmentStatus.ACTIVE)
                .stream()
                .map(e -> courseService.findByPublicId(e.getEnrollableId()))
                .map(course -> courseProgress(course, user.getId()))
                .sorted(
                        Comparator.comparing(
                                CourseProgressDto::lastActivityAt,
                                Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseProgressDto myCourse(UUID coursePublicId) {
        User user = currentUserProvider.currentUser();
        return courseProgress(courseService.findByPublicId(coursePublicId), user.getId());
    }

    private CourseProgressDto courseProgress(Course course, Long userId) {
        List<CourseContent> lessons =
                contentRepository.findAllByCourseIdOrderBySequenceOrderAsc(course.getId());
        Map<Long, ContentProgress> byContent =
                progressRepository.findAllByUserIdAndContentCourseId(userId, course.getId()).stream()
                        .collect(Collectors.toMap(p -> p.getContent().getId(), Function.identity()));
        return aggregate(course, lessons, byContent);
    }

    private static CourseProgressDto aggregate(
            Course course, List<CourseContent> lessons, Map<Long, ContentProgress> byContent) {
        int total = lessons.size();
        int done =
                (int)
                        lessons.stream()
                                .map(c -> byContent.get(c.getId()))
                                .filter(p -> p != null && p.isCompleted())
                                .count();
        UUID next =
                lessons.stream()
                        .filter(
                                c -> {
                                    ContentProgress p = byContent.get(c.getId());
                                    return p == null || !p.isCompleted();
                                })
                        .map(CourseContent::getPublicId)
                        .findFirst()
                        .orElse(null);
        LocalDateTime lastActivity =
                byContent.values().stream()
                        .map(ContentProgress::getUpdatedAt)
                        .filter(Objects::nonNull)
                        .max(Comparator.naturalOrder())
                        .orElse(null);
        int percent = total == 0 ? 0 : (int) Math.round(done * 100.0 / total);
        return new CourseProgressDto(
                course.getPublicId(),
                course.getTitle(),
                course.getThumbnailUrl(),
                total,
                done,
                percent,
                total > 0 && done == total,
                next,
                lastActivity);
    }

    private static AppUserPrincipal principal(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof AppUserPrincipal p) {
            return p;
        }
        return null;
    }
}
