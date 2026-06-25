package com.ortho.platform.formation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    Optional<Formation> findByPublicId(UUID publicId);

    List<Formation> findAllByPublishedTrue();
}
