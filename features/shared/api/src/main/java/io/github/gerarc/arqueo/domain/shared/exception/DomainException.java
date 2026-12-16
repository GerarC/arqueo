package io.github.gerarc.arqueo.domain.shared.exception;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Base class of domain exceptions.
 *
 * <p>They never carry user-facing text: only a stable error code and parameters. The user interface
 * translates them. The exception message is meant for developers and logs.
 */
public class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;
    private final HashMap<String, String> params; // HashMap keeps the exception serializable

    public DomainException(String code, Map<String, String> params, Throwable cause) {
        super(code + (params.isEmpty() ? "" : " " + params), cause);
        this.code = Objects.requireNonNull(code, "code");
        this.params = new HashMap<>(params);
    }

    public DomainException(String code, Map<String, String> params) {
        this(code, params, null);
    }

    /** Stable error code, used as translation key suffix by the UI. */
    public String code() {
        return code;
    }

    public Map<String, String> params() {
        return Collections.unmodifiableMap(params);
    }
}
