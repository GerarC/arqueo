package io.github.gerarc.arqueo.domain.importing.model;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * A document that is stored but has no statement because it failed or is unsupported.
 *
 * @param documentId id of the document
 * @param sha256     SHA-256 of the file
 * @param status     {@code FAILED} or {@code UNSUPPORTED}
 * @param code       stable code of the last reason
 * @param params     parameters of the last reason
 */
public record DocumentOverview(
        UUID documentId, String sha256, DocumentStatus status, String code, Map<String, String> params) {

    public DocumentOverview {
        Objects.requireNonNull(documentId, "documentId");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(code, "code");
        params = Map.copyOf(params);
    }
}
