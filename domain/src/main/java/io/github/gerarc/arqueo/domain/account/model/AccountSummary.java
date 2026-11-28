package io.github.gerarc.arqueo.domain.account.model;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * An account as the screens list it: its deterministic id, its identity and the name the user gave it.
 *
 * @param accountId deterministic id of the account
 * @param account   the account
 * @param alias     the user's own name for the account, if set
 */
public record AccountSummary(UUID accountId, Account account, Optional<String> alias) {

    public AccountSummary {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(alias, "alias");
    }
}
