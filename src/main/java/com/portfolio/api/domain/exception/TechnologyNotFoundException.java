package com.portfolio.api.domain.exception;

import java.util.UUID;

public class TechnologyNotFoundException extends DomainException {

    public TechnologyNotFoundException(UUID id) {
        super("Technology not found with id: " + id);
    }

    public TechnologyNotFoundException(String slug) {
        super("Technology not found with slug: " + slug);
    }
}
