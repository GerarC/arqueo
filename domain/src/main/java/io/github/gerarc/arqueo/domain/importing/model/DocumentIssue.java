package io.github.gerarc.arqueo.domain.importing.model;

import java.util.Map;
import java.util.Objects;

/**
 * A finding about a document, as a code and parameters (the UI translates it).
 *
 * @param severity how serious it is
 * @param code     stable code, for example {@code OVERLAP_MISMATCH}
 * @param params   parameters of the finding
 */
public record DocumentIssue(Severity severity, String code, Map<String, String> params) {

    /** How serious an issue is. */
    public enum Severity {
        ERROR,
        WARNING
    }

    public DocumentIssue {
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(code, "code");
        params = Map.copyOf(params);
    }
}
