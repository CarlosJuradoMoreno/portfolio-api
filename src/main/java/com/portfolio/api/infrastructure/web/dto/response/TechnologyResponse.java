package com.portfolio.api.infrastructure.web.dto.response;

import com.portfolio.api.domain.model.TechnologyCategory;

import java.util.UUID;

public record TechnologyResponse(
        UUID id,
        String slug,
        String name,
        TechnologyCategory category,
        String iconUrl
) {}
