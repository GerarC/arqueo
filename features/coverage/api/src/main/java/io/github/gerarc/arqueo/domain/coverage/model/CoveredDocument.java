package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.util.Objects;
import java.util.UUID;

/**
 * A stored statement that contributes to the coverage of an account.
 *
 * @param documentId     id of the document
 * @param sha256         SHA-256 of the file
 * @param parserId       parser that read it
 * @param period         the days it covers
 * @param reconciliation outcome of its checks
 */
public record CoveredDocument(
        UUID documentId,
        String sha256,
        String parserId,
        StatementPeriod period,
        ReconciliationStatus reconciliation,
        boolean readAgain) {

    /** A document that was read once. */
    public CoveredDocument(UUID documentId, String sha256, String parserId, StatementPeriod period,
            ReconciliationStatus reconciliation) {
        this(documentId, sha256, parserId, period, reconciliation, false);
    }

    public CoveredDocument {
        Objects.requireNonNull(documentId, "documentId");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(parserId, "parserId");
        Objects.requireNonNull(period, "period");
        Objects.requireNonNull(reconciliation, "reconciliation");
    }
}
