package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.SourceDocument;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Everything persistence needs to store one successfully read document in a single transaction.
 *
 * @param documentId id of the document ({@code FactIds.document(sha256)})
 * @param sha256     SHA-256 of the file
 * @param parserId   parser that read it
 * @param document   the parsed document
 * @param keys       one movement key per transaction of the document, in the same order
 * @param issues     warnings to store with the document
 * @param at         when the import happened
 */
public record DocumentImport(
        UUID documentId,
        String sha256,
        String parserId,
        SourceDocument document,
        List<MovementKey> keys,
        List<DocumentIssue> issues,
        Instant at) {

    public DocumentImport {
        Objects.requireNonNull(documentId, "documentId");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(parserId, "parserId");
        Objects.requireNonNull(document, "document");
        keys = List.copyOf(keys);
        issues = List.copyOf(issues);
        Objects.requireNonNull(at, "at");
        int transactions = switch (document) {
            case AccountStatement statement -> statement.transactions().size();
        };
        if (keys.size() != transactions) {
            throw new IllegalArgumentException("keys must have one entry per transaction");
        }
    }
}
