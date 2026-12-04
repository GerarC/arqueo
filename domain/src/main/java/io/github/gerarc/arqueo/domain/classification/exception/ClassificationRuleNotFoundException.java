package io.github.gerarc.arqueo.domain.classification.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;
import java.util.UUID;

/** The classification rule the request refers to does not exist. */
public class ClassificationRuleNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public ClassificationRuleNotFoundException(UUID ruleId) {
        super("classification.ruleNotFound", Map.of("ruleId", ruleId.toString()));
    }
}
