package com.ortho.platform.content;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentRepository extends JpaRepository<CourseContent, Long> {

    Optional<CourseContent> findByPublicId(UUID publicId);

    List<CourseContent> findAllByCourseIdOrderBySequenceOrderAsc(Long courseId);

    List<CourseContent> findAllBySessionIdOrderBySequenceOrderAsc(Long sessionId);
}
