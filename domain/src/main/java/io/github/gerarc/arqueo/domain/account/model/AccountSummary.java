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
 * @param previousAccountId the account this one continues, if the user linked one
 */
public record AccountSummary(UUID accountId, Account account, Optional<String> alias,
        Optional<UUID> previousAccountId) {

    /** An account with no previous account. */
    public AccountSummary(UUID accountId, Account account, Optional<String> alias) {
        this(accountId, account, alias, Optional.empty());
    }

    public AccountSummary {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(alias, "alias");
        Objects.requireNonNull(previousAccountId, "previousAccountId");
    }
}
