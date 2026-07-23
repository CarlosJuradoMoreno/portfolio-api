package com.portfolio.api.infrastructure.web.dto.response;

import com.portfolio.api.domain.model.ProjectStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record ProjectSummaryResponse(
        UUID id,
        String slug,
        String name,
        String summary,
        boolean featured,
        ProjectStatus status,
        int displayOrder,
        Set<TechnologyResponse> technologies,
        Instant createdAt,
        Instant updatedAt
) {}
