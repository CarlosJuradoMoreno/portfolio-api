package com.portfolio.api.application.port.out;

import com.portfolio.api.domain.model.Project;
import com.portfolio.api.domain.model.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ProjectRepository {

    Page<Project> findByStatusIn(Set<ProjectStatus> statuses, UUID technologyId, Boolean featured, Pageable pageable);

    Optional<Project> findById(UUID id);

    Optional<Project> findBySlug(String slug);

    Optional<Project> findPublishedBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    Project save(Project project);

    void deleteById(UUID id);
}
