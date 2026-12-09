package com.ortho.platform.progress;

import com.ortho.platform.progress.dto.CourseOutlineDto;
import com.ortho.platform.progress.dto.CourseProgressDto;
import com.ortho.platform.progress.dto.LessonProgressDto;
import com.ortho.platform.progress.dto.UpdateLessonProgressRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    /**
     * Course page ("playlist"): course, ordered lessons and, if logged in, enrollment + progress.
     * Public so the catalog can show a course's lessons before enrolling.
     */
    @GetMapping("/api/courses/{id}/outline")
    public CourseOutlineDto outline(@PathVariable("id") UUID id) {
        return progressService.outline(id);
    }

    @PutMapping("/api/progress/lessons/{lessonId}")
    @PreAuthorize("isAuthenticated()")
    public LessonProgressDto updateLesson(
            @PathVariable("lessonId") UUID lessonId,
            @Valid @RequestBody UpdateLessonProgressRequest request) {
        return progressService.updateLesson(lessonId, request);
    }

    @GetMapping("/api/progress/courses")
    @PreAuthorize("isAuthenticated()")
    public List<CourseProgressDto> myCourses() {
        return progressService.myCourses();
    }

    @GetMapping("/api/progress/courses/{courseId}")
    @PreAuthorize("isAuthenticated()")
    public CourseProgressDto myCourse(@PathVariable("courseId") UUID courseId) {
        return progressService.myCourse(courseId);
    }
}
