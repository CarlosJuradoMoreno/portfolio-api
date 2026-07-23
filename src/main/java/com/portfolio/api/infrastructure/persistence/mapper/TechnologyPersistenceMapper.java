package com.portfolio.api.infrastructure.persistence.mapper;

import com.portfolio.api.domain.model.Technology;
import com.portfolio.api.infrastructure.persistence.entity.TechnologyEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TechnologyPersistenceMapper {

    Technology toDomain(TechnologyEntity entity);

    TechnologyEntity toEntity(Technology domain);
}
