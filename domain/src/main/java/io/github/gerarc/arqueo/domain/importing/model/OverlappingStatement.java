package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A live statement of the same account whose period overlaps the one being imported.
 *
 * @param statementId id of the stored statement
 * @param documentId  id of its document
 * @param period      the days it covers
 * @param keys        the movement keys of all its rows
 */
public record OverlappingStatement(UUID statementId, UUID documentId, StatementPeriod period, List<MovementKey> keys) {

    public OverlappingStatement {
        Objects.requireNonNull(statementId, "statementId");
        Objects.requireNonNull(documentId, "documentId");
        Objects.requireNonNull(period, "period");
        keys = List.copyOf(keys);
    }
}
