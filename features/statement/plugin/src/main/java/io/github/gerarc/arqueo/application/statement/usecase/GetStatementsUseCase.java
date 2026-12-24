package io.github.gerarc.arqueo.application.statement.usecase;

import io.github.gerarc.arqueo.domain.statement.api.GetStatementsServicePort;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.util.List;
import java.util.Objects;

/** The stored statements of a document, in document order; empty when it was not imported. */
public final class GetStatementsUseCase implements GetStatementsServicePort {

    private final StatementQueryPort queries;

    public GetStatementsUseCase(StatementQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public List<Statement> getStatements(String sha256) {
        return queries.findBySha256(sha256);
    }
}
