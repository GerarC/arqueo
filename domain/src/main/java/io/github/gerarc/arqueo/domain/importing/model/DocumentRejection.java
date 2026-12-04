package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.importing.utils.FailureParams;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * A document that could not be imported, recorded by its hash only.
 *
 * @param sha256 SHA-256 of the file
 * @param status {@code FAILED} or {@code UNSUPPORTED}
 * @param code   stable code of the reason
 * @param params parameters of the reason; file names and paths are dropped on construction
 * @param at     when the attempt happened
 */
public record DocumentRejection(
        String sha256, DocumentStatus status, String code, Map<String, String> params, Instant at) {

    public DocumentRejection {
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(status, "status");
        if (status == DocumentStatus.IMPORTED) {
            throw new IllegalArgumentException("a rejection is FAILED or UNSUPPORTED");
        }
        Objects.requireNonNull(code, "code");
        params = FailureParams.sanitize(Objects.requireNonNull(params, "params"));
        Objects.requireNonNull(at, "at");
    }
}
