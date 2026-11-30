package io.github.gerarc.arqueo.domain.classification.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import java.util.Map;

/** The category cannot be accepted; the reason is a stable code such as blank, tooLong or controlCharacters. */
public class InvalidCategoryException extends DomainException {

    public InvalidCategoryException(String reason) {
        super("classification.invalidCategory", Map.of("reason", reason));
    }
}
