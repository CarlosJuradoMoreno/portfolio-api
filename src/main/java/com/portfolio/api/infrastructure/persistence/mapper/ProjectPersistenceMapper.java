package com.portfolio.api.infrastructure.persistence.mapper;

import com.portfolio.api.domain.model.Project;
import com.portfolio.api.infrastructure.persistence.entity.ProjectEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {TechnologyPersistenceMapper.class})
public interface ProjectPersistenceMapper {

    Project toDomain(ProjectEntity entity);

    ProjectEntity toEntity(Project domain);
}
