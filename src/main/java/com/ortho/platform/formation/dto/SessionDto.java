package com.ortho.platform.formation.dto;

import com.ortho.platform.common.enums.SessionStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public record SessionDto(
        UUID id,
        UUID formationId,
        String name,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer capacity,
        SessionStatus status) {}
