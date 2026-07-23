package com.portfolio.api.infrastructure.persistence.repository;

import com.portfolio.api.domain.model.ProjectStatus;
import com.portfolio.api.infrastructure.persistence.entity.ProjectEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface SpringProjectRepository extends JpaRepository<ProjectEntity, UUID> {

    Optional<ProjectEntity> findBySlug(String slug);

    Optional<ProjectEntity> findBySlugAndStatus(String slug, ProjectStatus status);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    @Query("""
            SELECT DISTINCT p FROM ProjectEntity p
            LEFT JOIN p.technologies t
            WHERE p.status IN :statuses
              AND (:technologyId IS NULL OR t.id = :technologyId)
              AND (:featured IS NULL OR p.featured = :featured)
            """)
    Page<ProjectEntity> findByStatusInAndFilters(
            @Param("statuses") Collection<ProjectStatus> statuses,
            @Param("technologyId") UUID technologyId,
            @Param("featured") Boolean featured,
            Pageable pageable
    );
}
