package io.github.gerarc.arqueo.domain.audit.model;

import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;

import java.util.Objects;

/**
 * A live document of the store.
 *
 * @param sha256   SHA-256 of the file
 * @param status   state of the document
 * @param parserId id of the parser that read it, or null when none did
 * @param attempts how many times it was imported
 */
public record AuditDocument(String sha256, DocumentStatus status, String parserId, int attempts) {

    public AuditDocument {
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(status, "status");
    }
}
