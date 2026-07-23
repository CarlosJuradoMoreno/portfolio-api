package com.portfolio.api.application.port.in;

import com.portfolio.api.domain.model.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface GetProjectsUseCase {

    Page<Project> getPublishedProjects(ProjectFilter filter, Pageable pageable);

    Page<Project> getAllProjects(ProjectFilter filter, Pageable pageable);

    record ProjectFilter(UUID technologyId, Boolean featured) {}
}
