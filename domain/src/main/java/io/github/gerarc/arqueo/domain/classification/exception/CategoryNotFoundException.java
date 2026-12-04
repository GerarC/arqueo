package io.github.gerarc.arqueo.domain.classification.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;
import java.util.UUID;

/** The category the request refers to does not exist. */
public class CategoryNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public CategoryNotFoundException(UUID categoryId) {
        super("classification.categoryNotFound", Map.of("categoryId", categoryId.toString()));
    }
}
