package io.github.gerarc.arqueo.domain.export.exception;

/** A table could not be written to its file. The code says why; the UI translates it. */
public class ExportException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Stable code of the failure: the file could not be written. */
    public static final String WRITE_FAILED = "export.writeFailed";

    private final String code;

    public ExportException(String code, Throwable cause) {
        super(code, cause);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
