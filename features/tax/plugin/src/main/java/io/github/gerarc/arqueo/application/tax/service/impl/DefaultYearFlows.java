package io.github.gerarc.arqueo.application.tax.service.impl;

import io.github.gerarc.arqueo.application.tax.service.YearFlows;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Reads the live movements of a calendar year, one list per currency the year's statements touch. */
public final class DefaultYearFlows implements YearFlows {

    private final AnalyticsQueryPort analytics;

    public DefaultYearFlows(AnalyticsQueryPort analytics) {
        this.analytics = analytics;
    }

    @Override
    public Map<Currency, List<FlowRow>> load(int year, List<StatementOverview> overviews) {
        DateRange range = DateRange.ofYear(year);
        Map<Currency, List<FlowRow>> flows = overviews.stream()
                .filter(overview -> overview.period().overlaps(range))
                .map(StatementOverview::currency)
                .distinct()
                .collect(Collectors.toMap(
                        Function.identity(),
                        currency -> analytics.findFlowRows(currency, range),
                        (a, _) -> a,
                        LinkedHashMap::new));
        return Collections.unmodifiableMap(flows);
    }
}
