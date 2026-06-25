package com.ortho.platform.course;

import com.ortho.platform.course.dto.CourseDto;
import com.ortho.platform.course.dto.CreateCourseRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /** Public catalog: only published courses. */
    @GetMapping
    public List<CourseDto> list() {
        return courseService.listPublished();
    }

    @GetMapping("/{id}")
    public CourseDto get(@PathVariable("id") UUID id) {
        return courseService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<CourseDto> create(@Valid @RequestBody CreateCourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.create(request));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public CourseDto publish(
            @PathVariable("id") UUID id,
            @RequestParam(name = "published", defaultValue = "true") boolean published) {
        return courseService.setPublished(id, published);
    }
}
