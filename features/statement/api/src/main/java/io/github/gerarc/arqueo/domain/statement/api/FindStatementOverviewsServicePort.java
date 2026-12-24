package io.github.gerarc.arqueo.domain.statement.api;

import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import java.util.List;

/** Summaries of every live stored statement. */
public interface FindStatementOverviewsServicePort {

    List<StatementOverview> findStatementOverviews();
}
