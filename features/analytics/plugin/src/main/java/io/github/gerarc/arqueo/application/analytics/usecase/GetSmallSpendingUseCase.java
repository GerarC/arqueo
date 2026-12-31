package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.application.analytics.utils.SmallSpendingCalculator;
import io.github.gerarc.arqueo.domain.analytics.api.GetSmallSpendingServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.SmallSpending;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import java.util.Objects;

/** See {@link GetSmallSpendingServicePort}. */
public final class GetSmallSpendingUseCase implements GetSmallSpendingServicePort {

    private final AnalyticsQueryPort queries;

    public GetSmallSpendingUseCase(AnalyticsQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public SmallSpending getSmallSpending(SummaryQuery query, Money limit) {
        Objects.requireNonNull(query, "query");
        Objects.requireNonNull(limit, "limit");
        return SmallSpendingCalculator.calculate(queries.findFlowRows(query.currency(), query.range()).stream()
                .filter(row -> query.includes(row.accountId())).toList(), limit);
    }
}
