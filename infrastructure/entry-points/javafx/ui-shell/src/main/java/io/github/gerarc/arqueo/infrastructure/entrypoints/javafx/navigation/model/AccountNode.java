package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * An account inside a year. Two nodes are the same node when year and account match: the texts may change
 * (after a rename or a language change) without the selection being lost.
 */
public record AccountNode(int year, UUID accountId, String label, String tooltip, Optional<String> alias,
        Optional<UUID> previousAccountId, AccountKind kind, String suggestedAlias, String institution)
        implements NavNode {

    /** A node without an institution name. */
    public AccountNode(int year, UUID accountId, String label, String tooltip, Optional<String> alias,
            Optional<UUID> previousAccountId, AccountKind kind, String suggestedAlias) {
        this(year, accountId, label, tooltip, alias, previousAccountId, kind, suggestedAlias, "");
    }

    /** A node without a suggested alias. */
    public AccountNode(int year, UUID accountId, String label, String tooltip, Optional<String> alias,
            Optional<UUID> previousAccountId, AccountKind kind) {
        this(year, accountId, label, tooltip, alias, previousAccountId, kind, "", "");
    }

    public AccountNode {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(previousAccountId, "previousAccountId");
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof AccountNode node && node.year == year && node.accountId.equals(accountId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(year, accountId);
    }
}
