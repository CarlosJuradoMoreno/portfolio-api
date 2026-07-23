package com.portfolio.api.infrastructure.persistence.adapter;

import com.portfolio.api.application.port.out.ProjectRepository;
import com.portfolio.api.domain.model.Project;
import com.portfolio.api.domain.model.ProjectStatus;
import com.portfolio.api.infrastructure.persistence.entity.ProjectEntity;
import com.portfolio.api.infrastructure.persistence.mapper.ProjectPersistenceMapper;
import com.portfolio.api.infrastructure.persistence.repository.SpringProjectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
public class ProjectPersistenceAdapter implements ProjectRepository {

    private final SpringProjectRepository springRepo;
    private final ProjectPersistenceMapper mapper;

    public ProjectPersistenceAdapter(SpringProjectRepository springRepo, ProjectPersistenceMapper mapper) {
        this.springRepo = springRepo;
        this.mapper = mapper;
    }

    @Override
    public Page<Project> findByStatusIn(Set<ProjectStatus> statuses, UUID technologyId, Boolean featured, Pageable pageable) {
        return springRepo.findByStatusInAndFilters(statuses, technologyId, featured, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return springRepo.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Project> findBySlug(String slug) {
        return springRepo.findBySlug(slug).map(mapper::toDomain);
    }

    @Override
    public Optional<Project> findPublishedBySlug(String slug) {
        return springRepo.findBySlugAndStatus(slug, ProjectStatus.PUBLISHED).map(mapper::toDomain);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return springRepo.existsBySlug(slug);
    }

    @Override
    public boolean existsBySlugAndIdNot(String slug, UUID id) {
        return springRepo.existsBySlugAndIdNot(slug, id);
    }

    @Override
    public Project save(Project project) {
        ProjectEntity entity = mapper.toEntity(project);
        return mapper.toDomain(springRepo.save(entity));
    }

    @Override
    public void deleteById(UUID id) {
        springRepo.deleteById(id);
    }
}
