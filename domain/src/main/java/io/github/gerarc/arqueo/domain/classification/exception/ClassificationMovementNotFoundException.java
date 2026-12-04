package io.github.gerarc.arqueo.domain.classification.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;
import java.util.UUID;

/** The movement the request refers to does not exist. */
public class ClassificationMovementNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public ClassificationMovementNotFoundException(UUID movementId) {
        super("classification.movementNotFound", Map.of("movementId", movementId.toString()));
    }
}
