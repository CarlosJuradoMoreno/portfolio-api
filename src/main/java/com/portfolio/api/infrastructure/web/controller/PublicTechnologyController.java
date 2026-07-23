package com.portfolio.api.infrastructure.web.controller;

import com.portfolio.api.application.port.in.GetTechnologiesUseCase;
import com.portfolio.api.infrastructure.web.dto.response.TechnologyResponse;
import com.portfolio.api.infrastructure.web.mapper.TechnologyWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/technologies")
@Tag(name = "Technologies", description = "Public technology endpoints")
public class PublicTechnologyController {

    private final GetTechnologiesUseCase getTechnologiesUseCase;
    private final TechnologyWebMapper mapper;

    public PublicTechnologyController(GetTechnologiesUseCase getTechnologiesUseCase, TechnologyWebMapper mapper) {
        this.getTechnologiesUseCase = getTechnologiesUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List all technologies")
    public ResponseEntity<List<TechnologyResponse>> listTechnologies() {
        List<TechnologyResponse> technologies = getTechnologiesUseCase.getAllTechnologies()
                .stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(technologies);
    }
}
