package io.github.gerarc.arqueo.application.analytics.extension;

import io.github.gerarc.arqueo.domain.analytics.model.FlowTotals;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.data.extension.EntitySource;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.MonthlyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;

import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.analytics.utils.constants.SummaryEntitySourceConstants.*;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.EARLIEST_DAY;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.LATEST_DAY;

/**
 * A read-only dataset: the income, expense and net of every month and currency, as the summary view counts them
 * (internal transfers count as neither). One row per month and currency.
 */
public final class SummaryEntitySource implements EntitySource {
    private final GetSummaryReportServicePort summary;
    private final GetCoverageReportServicePort coverage;

    public SummaryEntitySource(GetSummaryReportServicePort summary, GetCoverageReportServicePort coverage) {
        this.summary = Objects.requireNonNull(summary, SUMMARY);
        this.coverage = Objects.requireNonNull(coverage, COVERAGE);
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        DateRange fullRange = new DateRange(EARLIEST_DAY, LATEST_DAY);
        return coverage.getCoverageReport().currencies().stream()
                .flatMap(currency -> summary.getSummaryReport(new SummaryQuery(currency, fullRange))
                        .monthly().stream()
                        .map(flow -> toRow(currency, flow)))
                .toList();
    }

    private static Map<String, Object> toRow(Currency currency, MonthlyFlow flow) {
        FlowTotals totals = flow.totals();
        return Map.of(
                MONTH, flow.month().atDay(1),
                CURRENCY, currency.getCurrencyCode(),
                INCOME, totals.income().amount(),
                EXPENSE, totals.expense().amount(),
                NET, totals.net().amount()
        );
    }
}
