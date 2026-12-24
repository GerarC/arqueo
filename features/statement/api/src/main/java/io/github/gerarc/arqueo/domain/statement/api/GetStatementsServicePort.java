package io.github.gerarc.arqueo.domain.statement.api;

import io.github.gerarc.arqueo.domain.statement.model.Statement;
import java.util.List;

/** The stored statements of a document, in document order; empty when it was not imported. */
public interface GetStatementsServicePort {

    List<Statement> getStatements(String sha256);
}
