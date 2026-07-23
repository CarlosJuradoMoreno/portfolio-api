package com.portfolio.api.application.port.in;

import com.portfolio.api.domain.model.Technology;
import com.portfolio.api.domain.model.TechnologyCategory;

public interface CreateTechnologyUseCase {

    Technology createTechnology(CreateTechnologyCommand command);

    record CreateTechnologyCommand(
            String slug,
            String name,
            TechnologyCategory category,
            String iconUrl
    ) {}
}
