package io.github.gerarc.arqueo.domain.audit.model;

import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue.Severity;
import java.util.Map;
import java.util.Objects;

/**
 * A live finding about a document.
 *
 * @param sha256   SHA-256 of the file the finding is about
 * @param severity how serious it is
 * @param code     stable code (the UI translates it)
 * @param params   parameters of the finding
 */
public record AuditIssue(String sha256, Severity severity, String code, Map<String, String> params) {

    public AuditIssue {
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(code, "code");
        params = Map.copyOf(params);
    }
}
