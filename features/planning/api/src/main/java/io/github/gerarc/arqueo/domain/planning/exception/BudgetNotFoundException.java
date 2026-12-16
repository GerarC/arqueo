package io.github.gerarc.arqueo.domain.planning.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;
import java.util.UUID;

/** The budget the request refers to does not exist. */
public class BudgetNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public BudgetNotFoundException(UUID budgetId) {
        super("planning.budgetNotFound", Map.of("budgetId", budgetId.toString()));
    }
}
