package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.util.List;
import java.util.Objects;

/**
 * The statement was stored.
 *
 * @param sha256           SHA-256 of the file
 * @param parserId         parser that read it
 * @param account          the account it belongs to (that of the first statement of the document)
 * @param period           the days it covers (that of the first statement of the document)
 * @param newMovements     movements that were not known before, over all the statements of the document
 * @param matchedMovements movements already known from another statement, over all the statements
 * @param issues           warnings found while importing
 */
public record Imported(
        String sha256,
        String parserId,
        Account account,
        StatementPeriod period,
        int newMovements,
        int matchedMovements,
        List<DocumentIssue> issues) implements FileImportResult {

    public Imported {
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(parserId, "parserId");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(period, "period");
        issues = List.copyOf(issues);
    }
}
