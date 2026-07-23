package com.portfolio.api.application.port.in;

import com.portfolio.api.domain.model.Technology;
import com.portfolio.api.domain.model.TechnologyCategory;

import java.util.UUID;

public interface UpdateTechnologyUseCase {

    Technology updateTechnology(UUID id, UpdateTechnologyCommand command);

    record UpdateTechnologyCommand(
            String slug,
            String name,
            TechnologyCategory category,
            String iconUrl
    ) {}
}
