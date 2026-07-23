package com.portfolio.api.infrastructure.web.controller;

import com.portfolio.api.application.port.in.CreateTechnologyUseCase;
import com.portfolio.api.application.port.in.DeleteTechnologyUseCase;
import com.portfolio.api.application.port.in.UpdateTechnologyUseCase;
import com.portfolio.api.infrastructure.web.dto.request.CreateTechnologyRequest;
import com.portfolio.api.infrastructure.web.dto.request.UpdateTechnologyRequest;
import com.portfolio.api.infrastructure.web.dto.response.TechnologyResponse;
import com.portfolio.api.infrastructure.web.mapper.TechnologyWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/technologies")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Technologies", description = "Technology management endpoints (requires authentication)")
@SecurityRequirement(name = "bearerAuth")
public class AdminTechnologyController {

    private final CreateTechnologyUseCase createTechnologyUseCase;
    private final UpdateTechnologyUseCase updateTechnologyUseCase;
    private final DeleteTechnologyUseCase deleteTechnologyUseCase;
    private final TechnologyWebMapper mapper;

    public AdminTechnologyController(CreateTechnologyUseCase createTechnologyUseCase,
                                     UpdateTechnologyUseCase updateTechnologyUseCase,
                                     DeleteTechnologyUseCase deleteTechnologyUseCase,
                                     TechnologyWebMapper mapper) {
        this.createTechnologyUseCase = createTechnologyUseCase;
        this.updateTechnologyUseCase = updateTechnologyUseCase;
        this.deleteTechnologyUseCase = deleteTechnologyUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Create a technology")
    public ResponseEntity<TechnologyResponse> createTechnology(@Valid @RequestBody CreateTechnologyRequest request) {
        var technology = createTechnologyUseCase.createTechnology(new CreateTechnologyUseCase.CreateTechnologyCommand(
                request.slug(), request.name(), request.category(), request.iconUrl()
        ));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(technology.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(technology));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a technology")
    public ResponseEntity<TechnologyResponse> updateTechnology(@PathVariable UUID id,
                                                               @Valid @RequestBody UpdateTechnologyRequest request) {
        var technology = updateTechnologyUseCase.updateTechnology(id, new UpdateTechnologyUseCase.UpdateTechnologyCommand(
                request.slug(), request.name(), request.category(), request.iconUrl()
        ));
        return ResponseEntity.ok(mapper.toResponse(technology));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a technology")
    public ResponseEntity<Void> deleteTechnology(@PathVariable UUID id) {
        deleteTechnologyUseCase.deleteTechnology(id);
        return ResponseEntity.noContent().build();
    }
}
