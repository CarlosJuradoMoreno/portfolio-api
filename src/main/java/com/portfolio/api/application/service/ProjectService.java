package com.portfolio.api.application.service;

import com.portfolio.api.application.port.in.CreateProjectUseCase;
import com.portfolio.api.application.port.in.DeleteProjectUseCase;
import com.portfolio.api.application.port.in.GetProjectBySlugUseCase;
import com.portfolio.api.application.port.in.GetProjectsUseCase;
import com.portfolio.api.application.port.in.UpdateProjectUseCase;
import com.portfolio.api.application.port.out.ProjectRepository;
import com.portfolio.api.application.port.out.TechnologyRepository;
import com.portfolio.api.domain.exception.ProjectNotFoundException;
import com.portfolio.api.domain.exception.SlugAlreadyExistsException;
import com.portfolio.api.domain.model.Project;
import com.portfolio.api.domain.model.ProjectStatus;
import com.portfolio.api.domain.model.Technology;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class ProjectService implements
        GetProjectsUseCase,
        GetProjectBySlugUseCase,
        CreateProjectUseCase,
        UpdateProjectUseCase,
        DeleteProjectUseCase {

    private final ProjectRepository projectRepository;
    private final TechnologyRepository technologyRepository;

    public ProjectService(ProjectRepository projectRepository, TechnologyRepository technologyRepository) {
        this.projectRepository = projectRepository;
        this.technologyRepository = technologyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Project> getPublishedProjects(ProjectFilter filter, Pageable pageable) {
        return projectRepository.findByStatusIn(Set.of(ProjectStatus.PUBLISHED), filter.technologyId(), filter.featured(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Project> getAllProjects(ProjectFilter filter, Pageable pageable) {
        return projectRepository.findByStatusIn(Set.of(ProjectStatus.values()), filter.technologyId(), filter.featured(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Project getPublishedProjectBySlug(String slug) {
        return projectRepository.findPublishedBySlug(slug)
                .orElseThrow(() -> new ProjectNotFoundException(slug));
    }

    @Override
    public Project createProject(CreateProjectCommand command) {
        if (projectRepository.existsBySlug(command.slug())) {
            throw new SlugAlreadyExistsException(command.slug());
        }
        Set<Technology> technologies = technologyRepository.findAllByIds(command.technologyIds());
        Project project = new Project(
                UUID.randomUUID(),
                command.slug(),
                command.name(),
                command.summary(),
                command.description(),
                command.repositoryUrl(),
                command.liveUrl(),
                command.featured(),
                command.status(),
                command.displayOrder(),
                technologies,
                Instant.now(),
                Instant.now(),
                0L
        );
        return projectRepository.save(project);
    }

    @Override
    public Project updateProject(UUID id, UpdateProjectCommand command) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        if (projectRepository.existsBySlugAndIdNot(command.slug(), id)) {
            throw new SlugAlreadyExistsException(command.slug());
        }
        Set<Technology> technologies = technologyRepository.findAllByIds(command.technologyIds());
        project.update(
                command.slug(),
                command.name(),
                command.summary(),
                command.description(),
                command.repositoryUrl(),
                command.liveUrl(),
                command.featured(),
                command.status(),
                command.displayOrder(),
                technologies
        );
        return projectRepository.save(project);
    }

    @Override
    public void deleteProject(UUID id) {
        if (projectRepository.findById(id).isEmpty()) {
            throw new ProjectNotFoundException(id);
        }
        projectRepository.deleteById(id);
    }
}
