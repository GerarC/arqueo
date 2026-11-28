package io.github.gerarc.arqueo.domain.account.model;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Request to set, change or remove the alias of an account.
 *
 * @param accountId deterministic id of the account
 * @param alias     the new alias; empty or blank removes the alias
 */
public record UpdateAccountAliasCommand(UUID accountId, Optional<String> alias) {

    public UpdateAccountAliasCommand {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(alias, "alias");
    }
}
