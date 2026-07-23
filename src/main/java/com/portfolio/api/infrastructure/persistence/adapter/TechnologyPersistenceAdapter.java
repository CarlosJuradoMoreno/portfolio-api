package com.portfolio.api.infrastructure.persistence.adapter;

import com.portfolio.api.application.port.out.TechnologyRepository;
import com.portfolio.api.domain.model.Technology;
import com.portfolio.api.infrastructure.persistence.entity.TechnologyEntity;
import com.portfolio.api.infrastructure.persistence.mapper.TechnologyPersistenceMapper;
import com.portfolio.api.infrastructure.persistence.repository.SpringTechnologyRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class TechnologyPersistenceAdapter implements TechnologyRepository {

    private final SpringTechnologyRepository springRepo;
    private final TechnologyPersistenceMapper mapper;

    public TechnologyPersistenceAdapter(SpringTechnologyRepository springRepo, TechnologyPersistenceMapper mapper) {
        this.springRepo = springRepo;
        this.mapper = mapper;
    }

    @Override
    public List<Technology> findAll() {
        return springRepo.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Technology> findById(UUID id) {
        return springRepo.findById(id).map(mapper::toDomain);
    }

    @Override
    public Set<Technology> findAllByIds(Set<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }
        return springRepo.findAllByIdIn(ids).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toSet());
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
    public Technology save(Technology technology) {
        TechnologyEntity entity = mapper.toEntity(technology);
        return mapper.toDomain(springRepo.save(entity));
    }

    @Override
    public void deleteById(UUID id) {
        springRepo.deleteById(id);
    }
}
