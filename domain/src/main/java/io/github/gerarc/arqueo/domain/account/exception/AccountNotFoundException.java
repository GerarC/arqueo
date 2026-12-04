package io.github.gerarc.arqueo.domain.account.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;
import java.util.UUID;

/** The account the request refers to does not exist. */
public class AccountNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public AccountNotFoundException(UUID accountId) {
        super("account.notFound", Map.of("accountId", accountId.toString()));
    }
}
