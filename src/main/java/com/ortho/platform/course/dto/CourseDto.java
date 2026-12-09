package com.ortho.platform.course.dto;

import com.ortho.platform.common.enums.AccessType;
import java.math.BigDecimal;
import java.util.UUID;

public record CourseDto(
        UUID id,
        String title,
        String slug,
        String description,
        AccessType accessType,
        BigDecimal price,
        String currency,
        String thumbnailUrl,
        boolean published,
        UUID instructorId) {}
