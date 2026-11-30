package io.github.gerarc.arqueo.domain.statement.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import java.util.Map;

/** No parser recognises the document. */
public class UnsupportedStatementException extends DomainException {

    public UnsupportedStatementException() {
        super("statement.unsupported", Map.of());
    }
}
