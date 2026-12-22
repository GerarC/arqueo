package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.Currency;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * What the coverage calculation needs to know about a stored (live) statement.
 *
 * @param statementId    id of the statement
 * @param documentId     id of the document it came from
 * @param sha256         SHA-256 of the file
 * @param parserId       id of the parser that read it
 * @param account        the account it belongs to
 * @param period         the days it covers
 * @param openingBalance balance at the start of the period, with the place it was read from; empty when the
 *                       document prints none (a portfolio snapshot)
 * @param closingBalance balance at the end of the period, with the place it was read from
 * @param reconciliation outcome of the checks
 */
public record StatementOverview(
        UUID statementId,
        UUID documentId,
        String sha256,
        String parserId,
        Account account,
        StatementPeriod period,
        Optional<SourcedMoney> openingBalance,
        SourcedMoney closingBalance,
        ReconciliationStatus reconciliation,
        boolean readAgain) {

    /** A statement of a document that was read once. */
    public StatementOverview(UUID statementId, UUID documentId, String sha256, String parserId, Account account,
            StatementPeriod period, Optional<SourcedMoney> openingBalance, SourcedMoney closingBalance,
            ReconciliationStatus reconciliation) {
        this(statementId, documentId, sha256, parserId, account, period, openingBalance, closingBalance,
                reconciliation, false);
    }

    public StatementOverview {
        Objects.requireNonNull(statementId, "statementId");
        Objects.requireNonNull(documentId, "documentId");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(parserId, "parserId");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(period, "period");
        Objects.requireNonNull(openingBalance, "openingBalance");
        Objects.requireNonNull(closingBalance, "closingBalance");
        Objects.requireNonNull(reconciliation, "reconciliation");
    }

    /** The currency of the statement: the ledger of the account it belongs to. */
    public Currency currency() {
        return closingBalance.money().currency();
    }

    /** Deterministic id of the account. */
    public UUID accountId() {
        return account.id();
    }
}
