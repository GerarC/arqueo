package io.github.gerarc.arqueo.domain.importing.model;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A live document the store already knows. A soft-deleted document is not reported as known.
 *
 * @param documentId id of the document
 * @param sha256     SHA-256 of the file
 * @param status     how the last attempt ended
 * @param parserId   parser that read it, when it was imported
 * @param attempts   how many times an import was attempted
 */
public record KnownDocument(
        UUID documentId, String sha256, DocumentStatus status, Optional<String> parserId, int attempts,
        int parserRevision) {

    /** A document read with the first revision of its parser. */
    public KnownDocument(UUID documentId, String sha256, DocumentStatus status, Optional<String> parserId,
            int attempts) {
        this(documentId, sha256, status, parserId, attempts, 1);
    }

    public KnownDocument {
        Objects.requireNonNull(documentId, "documentId");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(parserId, "parserId");
    }
}
