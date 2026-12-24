package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.domain.analytics.api.ListFlowRowsServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

/** The live movements of a currency booked inside the inclusive range. */
public final class ListFlowRowsUseCase implements ListFlowRowsServicePort {

    private final AnalyticsQueryPort queries;

    public ListFlowRowsUseCase(AnalyticsQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public List<FlowRow> listFlowRows(Currency currency, DateRange range) {
        return queries.findFlowRows(currency, range);
    }
}
