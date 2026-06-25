package com.ortho.platform.formation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationSessionRepository extends JpaRepository<FormationSession, Long> {

    Optional<FormationSession> findByPublicId(UUID publicId);

    List<FormationSession> findAllByFormationId(Long formationId);
}
