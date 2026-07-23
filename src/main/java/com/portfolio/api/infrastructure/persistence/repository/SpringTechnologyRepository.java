package com.portfolio.api.infrastructure.persistence.repository;

import com.portfolio.api.infrastructure.persistence.entity.TechnologyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;
import java.util.UUID;

public interface SpringTechnologyRepository extends JpaRepository<TechnologyEntity, UUID> {

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    Set<TechnologyEntity> findAllByIdIn(Set<UUID> ids);
}
