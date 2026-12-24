package io.github.gerarc.arqueo.application.statement.usecase;

import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.util.List;
import java.util.Objects;

/** Summaries of every live stored statement. */
public final class FindStatementOverviewsUseCase implements FindStatementOverviewsServicePort {

    private final StatementQueryPort queries;

    public FindStatementOverviewsUseCase(StatementQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public List<StatementOverview> findStatementOverviews() {
        return queries.findOverviews();
    }
}
