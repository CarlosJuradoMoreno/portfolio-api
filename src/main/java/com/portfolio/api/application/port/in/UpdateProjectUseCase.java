package com.portfolio.api.application.port.in;

import com.portfolio.api.domain.model.Project;
import com.portfolio.api.domain.model.ProjectStatus;

import java.util.Set;
import java.util.UUID;

public interface UpdateProjectUseCase {

    Project updateProject(UUID id, UpdateProjectCommand command);

    record UpdateProjectCommand(
            String slug,
            String name,
            String summary,
            String description,
            String repositoryUrl,
            String liveUrl,
            boolean featured,
            ProjectStatus status,
            int displayOrder,
            Set<UUID> technologyIds
    ) {}
}
