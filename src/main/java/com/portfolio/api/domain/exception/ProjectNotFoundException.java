package com.portfolio.api.domain.exception;

import java.util.UUID;

public class ProjectNotFoundException extends DomainException {

    public ProjectNotFoundException(UUID id) {
        super("Project not found with id: " + id);
    }

    public ProjectNotFoundException(String slug) {
        super("Project not found with slug: " + slug);
    }
}
