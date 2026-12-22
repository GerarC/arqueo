package io.github.gerarc.arqueo.domain.importing.model;

import java.time.Instant;
import java.util.*;

/**
 * Everything persistence needs to store one successfully read document in a single transaction.
 *
 * @param documentId id of the document ({@code FactIds.document(sha256)})
 * @param sha256     SHA-256 of the file
 * @param parserId   parser that read it
 * @param statements the statements of the document, one per currency section, with their ordinal and keys; never
 *                   empty
 * @param issues     warnings to store with the document
 * @param at         when the import happened
 */
public record DocumentImport(
        UUID documentId,
        String sha256,
        String parserId,
        List<ImportedStatement> statements,
        List<DocumentIssue> issues,
        Instant at,
        int parserRevision) {

    public DocumentImport(UUID documentId, String sha256, String parserId, List<ImportedStatement> statements,
            List<DocumentIssue> issues, Instant at) {
        this(documentId, sha256, parserId, statements, issues, at, 1);
    }

    public DocumentImport {
        Objects.requireNonNull(documentId, "documentId");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(parserId, "parserId");
        statements = List.copyOf(statements);
        if (statements.isEmpty()) {
            throw new IllegalArgumentException("a document has at least one statement");
        }
        Set<Integer> ordinals = new HashSet<>();
        for (ImportedStatement statement : statements) {
            if (!ordinals.add(statement.ordinal())) {
                throw new IllegalArgumentException("two statements share the ordinal " + statement.ordinal());
            }
        }
        issues = List.copyOf(issues);
        Objects.requireNonNull(at, "at");
    }
}
