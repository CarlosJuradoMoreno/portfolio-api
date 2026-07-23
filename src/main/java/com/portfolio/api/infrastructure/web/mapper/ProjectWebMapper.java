package com.portfolio.api.infrastructure.web.mapper;

import com.portfolio.api.domain.model.Project;
import com.portfolio.api.infrastructure.web.dto.response.ProjectResponse;
import com.portfolio.api.infrastructure.web.dto.response.ProjectSummaryResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {TechnologyWebMapper.class})
public interface ProjectWebMapper {

    ProjectResponse toResponse(Project project);

    ProjectSummaryResponse toSummaryResponse(Project project);
}
