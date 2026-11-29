package io.github.gerarc.arqueo.domain.account.model;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Request to set, change or remove the link from an account to the account it continues.
 *
 * @param accountId         deterministic id of the account
 * @param previousAccountId the previous account; empty removes the link
 */
public record LinkPreviousAccountCommand(UUID accountId, Optional<UUID> previousAccountId) {

    public LinkPreviousAccountCommand {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(previousAccountId, "previousAccountId");
    }
}
