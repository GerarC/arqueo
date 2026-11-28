package io.github.gerarc.arqueo.domain.extraction.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import java.util.Map;

/** A PDF could not be read. */
public class PdfExtractionException extends DomainException {

    private static final long serialVersionUID = 1L;

    /** Why the extraction failed. */
    public enum Reason {
        /** The file is protected and no password was available. */
        PASSWORD_REQUIRED,
        /** The file is protected and none of the passwords tried opened it. */
        WRONG_PASSWORD,
        /** The file opened, but its permissions forbid extracting text. */
        EXTRACTION_NOT_PERMITTED,
        /** The file is damaged or is not a readable PDF. */
        UNREADABLE_PDF
    }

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
