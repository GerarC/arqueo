package io.github.gerarc.arqueo.domain.extraction.exception;

import io.github.gerarc.arqueo.domain.extraction.model.Reason;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** A PDF could not be read. */
public class PdfExtractionException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final Reason reason;

    public PdfExtractionException(Reason reason, Map<String, String> params, Throwable cause) {
        super("pdf.extraction." + reason.name(), params, cause);
        this.reason = reason;
    }

    public PdfExtractionException(Reason reason, Map<String, String> params) {
        this(reason, params, null);
    }

    public Reason reason() {
        return reason;
    }
}
