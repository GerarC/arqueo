package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** What the navigation tree holds: a year, an institution inside a year, or an account inside an institution. */
public sealed interface NavNode {

    int year();

    /** A year of the history. */
    record YearNode(int year) implements NavNode {
    }

    /**
     * An institution (the entity that issues the accounts) inside a year. Two nodes are the same node when year and
     * institution code match: the label may change (a language change) without the selection being lost.
     */
    record InstitutionNode(int year, String institutionCode, String label) implements NavNode {

        public InstitutionNode {
            Objects.requireNonNull(institutionCode, "institutionCode");
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof InstitutionNode node && node.year == year
                    && node.institutionCode.equals(institutionCode);
        }

        @Override
        public int hashCode() {
            return Objects.hash(year, institutionCode);
        }
    }

    /**
     * An account inside a year. Two nodes are the same node when year and account match: the texts may change
     * (after a rename or a language change) without the selection being lost.
     */
    record AccountNode(int year, UUID accountId, String label, String tooltip, Optional<String> alias,
            Optional<UUID> previousAccountId, AccountKind kind) implements NavNode {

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
}
