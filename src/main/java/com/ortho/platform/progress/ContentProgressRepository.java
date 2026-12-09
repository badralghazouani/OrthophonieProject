package com.ortho.platform.progress;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentProgressRepository extends JpaRepository<ContentProgress, Long> {

    Optional<ContentProgress> findByUserIdAndContentId(Long userId, Long contentId);

    List<ContentProgress> findAllByUserIdAndContentCourseId(Long userId, Long courseId);
}
