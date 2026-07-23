package com.portfolio.api.infrastructure.web.controller;

import com.portfolio.api.application.port.in.GetProjectBySlugUseCase;
import com.portfolio.api.application.port.in.GetProjectsUseCase;
import com.portfolio.api.application.port.in.GetProjectsUseCase.ProjectFilter;
import com.portfolio.api.infrastructure.web.dto.response.ProjectResponse;
import com.portfolio.api.infrastructure.web.dto.response.ProjectSummaryResponse;
import com.portfolio.api.infrastructure.web.mapper.ProjectWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
@Tag(name = "Projects", description = "Public project endpoints")
public class PublicProjectController {

    private final GetProjectsUseCase getProjectsUseCase;
    private final GetProjectBySlugUseCase getProjectBySlugUseCase;
    private final ProjectWebMapper mapper;

    public PublicProjectController(GetProjectsUseCase getProjectsUseCase,
                                   GetProjectBySlugUseCase getProjectBySlugUseCase,
                                   ProjectWebMapper mapper) {
        this.getProjectsUseCase = getProjectsUseCase;
        this.getProjectBySlugUseCase = getProjectBySlugUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List published projects")
    public ResponseEntity<Page<ProjectSummaryResponse>> listProjects(
            @RequestParam(required = false) UUID technologyId,
            @RequestParam(required = false) Boolean featured,
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ProjectSummaryResponse> page = getProjectsUseCase
                .getPublishedProjects(new ProjectFilter(technologyId, featured), pageable)
                .map(mapper::toSummaryResponse);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get a published project by slug")
    public ResponseEntity<ProjectResponse> getProject(@PathVariable String slug) {
        return ResponseEntity.ok(mapper.toResponse(getProjectBySlugUseCase.getPublishedProjectBySlug(slug)));
    }
}
