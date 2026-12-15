package io.github.gerarc.arqueo.pluginapi.domain.parser.exception;

/** The document is not laid out the way the parser expects; the position says where. */
public class StatementFormatException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String reason;
    private final int page;
    private final int line;

    /**
     * @param reason short camelCase reason (for example {@code missingOpeningBalance})
     * @param page   1-based page, or 0 when it is not tied to a page
     * @param line   1-based line, or 0 when it is not tied to a line
     */
    public StatementFormatException(String reason, int page, int line) {
        super(reason + " (page " + page + ", line " + line + ")");
        this.reason = reason;
        this.page = page;
        this.line = line;
    }

    public String reason() {
        return reason;
    }

    public int page() {
        return page;
    }

    public int line() {
        return line;
    }
}
