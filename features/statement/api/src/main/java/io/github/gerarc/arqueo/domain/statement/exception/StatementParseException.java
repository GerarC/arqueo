package io.github.gerarc.arqueo.domain.statement.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.HashMap;
import java.util.Map;

/** The document does not have the layout the parser expects; the position says where. */
public class StatementParseException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * @param reason short camelCase reason; the code becomes {@code statement.parse.<reason>}
     * @param page   1-based page where the problem is (0 if it is not tied to a page)
     * @param line   1-based line on that page (0 if it is not tied to a line)
     * @param params extra parameters, e.g. the label that was not found
     */
    public StatementParseException(String reason, int page, int line, Map<String, String> params) {
        super("statement.parse." + reason, withPosition(page, line, params));
    }

    public StatementParseException(String reason, int page, int line) {
        this(reason, page, line, Map.of());
    }

    private static Map<String, String> withPosition(int page, int line, Map<String, String> params) {
        Map<String, String> all = new HashMap<>(params);
        all.put("page", String.valueOf(page));
        all.put("line", String.valueOf(line));
        return all;
    }
}
