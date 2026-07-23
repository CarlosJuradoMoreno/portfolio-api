package com.portfolio.api.domain.exception;

public class SlugAlreadyExistsException extends DomainException {

    public SlugAlreadyExistsException(String slug) {
        super("Slug already exists: " + slug);
    }
}
