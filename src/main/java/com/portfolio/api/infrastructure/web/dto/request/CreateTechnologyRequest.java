package com.portfolio.api.infrastructure.web.dto.request;

import com.portfolio.api.domain.model.TechnologyCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTechnologyRequest(

        @NotBlank
        @Size(max = 100)
        @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Slug must be lowercase alphanumeric with hyphens")
        String slug,

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        TechnologyCategory category,

        @Size(max = 500)
        String iconUrl
) {}
