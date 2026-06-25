package com.ortho.platform.formation.dto;

import com.ortho.platform.common.enums.AccessType;
import java.math.BigDecimal;
import java.util.UUID;

public record FormationDto(
        UUID id,
        String title,
        String description,
        AccessType accessType,
        BigDecimal basePrice,
        String currency,
        boolean published,
        UUID instructorId) {}
