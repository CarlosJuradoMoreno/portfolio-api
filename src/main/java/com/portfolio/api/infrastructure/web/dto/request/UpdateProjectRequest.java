package com.portfolio.api.infrastructure.web.dto.request;

import com.portfolio.api.domain.model.ProjectStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record UpdateProjectRequest(

        @NotBlank
        @Size(max = 100)
        @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Slug must be lowercase alphanumeric with hyphens")
        String slug,

        @NotBlank
        @Size(max = 200)
        String name,

        @NotBlank
        @Size(max = 500)
        String summary,

        @Size(max = 10000)
        String description,

        @Size(max = 500)
        String repositoryUrl,

        @Size(max = 500)
        String liveUrl,

        boolean featured,

        @NotNull
        ProjectStatus status,

        @Min(0)
        int displayOrder,

        Set<UUID> technologyIds
) {}
