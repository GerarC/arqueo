package io.github.gerarc.arqueo.domain.planning.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** The budget cannot be accepted; the reason is a stable code such as capNotPositive or categoryNotExpense. */
public class InvalidBudgetException extends DomainException {

    private static final long serialVersionUID = 1L;

    public InvalidBudgetException(String reason) {
        super("planning.invalidBudget", Map.of("reason", reason));
    }
}
