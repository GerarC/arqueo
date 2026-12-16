package io.github.gerarc.arqueo.domain.statement.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** No parser recognises the document. */
public class UnsupportedStatementException extends DomainException {

    private static final long serialVersionUID = 1L;

    public UnsupportedStatementException() {
        super("statement.unsupported", Map.of());
    }
}
