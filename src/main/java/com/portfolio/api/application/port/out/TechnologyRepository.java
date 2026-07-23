package com.portfolio.api.application.port.out;

import com.portfolio.api.domain.model.Technology;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TechnologyRepository {

    List<Technology> findAll();

    Optional<Technology> findById(UUID id);

    Set<Technology> findAllByIds(Set<UUID> ids);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    Technology save(Technology technology);

    void deleteById(UUID id);
}
