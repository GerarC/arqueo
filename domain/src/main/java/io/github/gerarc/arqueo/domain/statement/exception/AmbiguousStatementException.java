package io.github.gerarc.arqueo.domain.statement.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import java.util.List;
import java.util.Map;

/** More than one parser recognises the document, so none is picked silently. */
public class AmbiguousStatementException extends DomainException {

    public AmbiguousStatementException(List<String> parserIds) {
        super("statement.ambiguous", Map.of("parsers", String.join(",", parserIds)));
    }
}
