package com.portfolio.api.application.port.in;

import com.portfolio.api.domain.model.Project;

public interface GetProjectBySlugUseCase {

    Project getPublishedProjectBySlug(String slug);
}
