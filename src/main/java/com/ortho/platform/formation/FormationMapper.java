package com.ortho.platform.formation;

import com.ortho.platform.formation.dto.FormationDto;
import com.ortho.platform.formation.dto.SessionDto;

public final class FormationMapper {

    private FormationMapper() {}

    public static FormationDto toDto(Formation formation) {
        return new FormationDto(
                formation.getPublicId(),
                formation.getTitle(),
                formation.getDescription(),
                formation.getAccessType(),
                formation.getBasePrice(),
                formation.getCurrency(),
                formation.isPublished(),
                formation.getInstructor().getPublicId());
    }

    public static SessionDto toDto(FormationSession session) {
        return new SessionDto(
                session.getPublicId(),
                session.getFormation().getPublicId(),
                session.getName(),
                session.getStartDate(),
                session.getEndDate(),
                session.getCapacity(),
                session.getStatus());
    }
}
