package io.github.gerarc.arqueo.domain.data.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/**
 * A query that cannot be answered: it names an entity or field the catalog does not have, or a value or aggregate of
 * the wrong type. Carries an error code and the names involved, never text.
 */
public class DataQueryException extends DomainException {

    private static final long serialVersionUID = 1L;

    public DataQueryException(String code, String... names) {
        super(code, names.length == 0 ? Map.of() : names.length == 1 ? Map.of("name", names[0])
                : Map.of("entity", names[0], "name", names[1]));
    }
}
