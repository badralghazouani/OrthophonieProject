package com.ortho.platform.course;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByPublicId(UUID publicId);

    List<Course> findAllByPublishedTrue();

    boolean existsBySlug(String slug);
}
