package com.portfolio.api.infrastructure.web.mapper;

import com.portfolio.api.domain.model.Technology;
import com.portfolio.api.infrastructure.web.dto.response.TechnologyResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TechnologyWebMapper {

    TechnologyResponse toResponse(Technology technology);
}
