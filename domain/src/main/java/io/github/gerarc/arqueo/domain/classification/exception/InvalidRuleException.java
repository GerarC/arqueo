package io.github.gerarc.arqueo.domain.classification.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import java.util.Map;
import java.util.UUID;

/** The rule cannot be accepted: the field says which part of it is wrong and the reason is a stable code. */
public class InvalidRuleException extends DomainException {

    private static final long serialVersionUID = 1L;

    public InvalidRuleException(String field, String reason) {
        super("classification.invalidRule", Map.of("field", field, "reason", reason));
    }
}
