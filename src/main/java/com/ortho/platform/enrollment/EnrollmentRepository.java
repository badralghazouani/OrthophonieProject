package com.ortho.platform.enrollment;

import com.ortho.platform.common.enums.EnrollableType;
import com.ortho.platform.common.enums.EnrollmentStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByUserIdAndEnrollableTypeAndEnrollableIdAndStatus(
            Long userId, EnrollableType enrollableType, UUID enrollableId, EnrollmentStatus status);

    boolean existsByUserIdAndEnrollableTypeAndEnrollableId(
            Long userId, EnrollableType enrollableType, UUID enrollableId);

    List<Enrollment> findAllByUserId(Long userId);

    Optional<Enrollment> findByUserIdAndEnrollableTypeAndEnrollableId(
            Long userId, EnrollableType enrollableType, UUID enrollableId);

    List<Enrollment> findAllByUserIdAndEnrollableTypeAndStatus(
            Long userId, EnrollableType enrollableType, EnrollmentStatus status);
}
