package com.portfolio.api.infrastructure.web.controller;

import com.portfolio.api.application.port.in.CreateProjectUseCase;
import com.portfolio.api.application.port.in.DeleteProjectUseCase;
import com.portfolio.api.application.port.in.GetProjectsUseCase;
import com.portfolio.api.application.port.in.GetProjectsUseCase.ProjectFilter;
import com.portfolio.api.application.port.in.UpdateProjectUseCase;
import com.portfolio.api.infrastructure.web.dto.request.CreateProjectRequest;
import com.portfolio.api.infrastructure.web.dto.request.UpdateProjectRequest;
import com.portfolio.api.infrastructure.web.dto.response.ProjectResponse;
import com.portfolio.api.infrastructure.web.dto.response.ProjectSummaryResponse;
import com.portfolio.api.infrastructure.web.mapper.ProjectWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/projects")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Projects", description = "Project management endpoints (requires authentication)")
@SecurityRequirement(name = "bearerAuth")
public class AdminProjectController {

    private final GetProjectsUseCase getProjectsUseCase;
    private final CreateProjectUseCase createProjectUseCase;
    private final UpdateProjectUseCase updateProjectUseCase;
    private final DeleteProjectUseCase deleteProjectUseCase;
    private final ProjectWebMapper mapper;

    public AdminProjectController(GetProjectsUseCase getProjectsUseCase,
                                  CreateProjectUseCase createProjectUseCase,
                                  UpdateProjectUseCase updateProjectUseCase,
                                  DeleteProjectUseCase deleteProjectUseCase,
                                  ProjectWebMapper mapper) {
        this.getProjectsUseCase = getProjectsUseCase;
        this.createProjectUseCase = createProjectUseCase;
        this.updateProjectUseCase = updateProjectUseCase;
        this.deleteProjectUseCase = deleteProjectUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List all projects (all statuses)")
    public ResponseEntity<Page<ProjectSummaryResponse>> listProjects(
            @RequestParam(required = false) UUID technologyId,
            @RequestParam(required = false) Boolean featured,
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ProjectSummaryResponse> page = getProjectsUseCase
                .getAllProjects(new ProjectFilter(technologyId, featured), pageable)
                .map(mapper::toSummaryResponse);
        return ResponseEntity.ok(page);
    }

    @PostMapping
    @Operation(summary = "Create a project")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request) {
        var project = createProjectUseCase.createProject(new CreateProjectUseCase.CreateProjectCommand(
                request.slug(), request.name(), request.summary(), request.description(),
                request.repositoryUrl(), request.liveUrl(), request.featured(), request.status(),
                request.displayOrder(), request.technologyIds() != null ? request.technologyIds() : Set.of()
        ));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(project.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(project));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a project")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable UUID id,
                                                         @Valid @RequestBody UpdateProjectRequest request) {
        var project = updateProjectUseCase.updateProject(id, new UpdateProjectUseCase.UpdateProjectCommand(
                request.slug(), request.name(), request.summary(), request.description(),
                request.repositoryUrl(), request.liveUrl(), request.featured(), request.status(),
                request.displayOrder(), request.technologyIds() != null ? request.technologyIds() : Set.of()
        ));
        return ResponseEntity.ok(mapper.toResponse(project));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a project")
    public ResponseEntity<Void> deleteProject(@PathVariable UUID id) {
        deleteProjectUseCase.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
}
