package io.github.gerarc.arqueo.domain.classification.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import java.util.Map;
import java.util.UUID;

/** The category cannot be accepted; the reason is a stable code such as blank, tooLong or controlCharacters. */
public class InvalidCategoryException extends DomainException {

    private static final long serialVersionUID = 1L;

    public InvalidCategoryException(String reason) {
        super("classification.invalidCategory", Map.of("reason", reason));
    }
}
