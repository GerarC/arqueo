package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import java.time.LocalDate;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Reads the live movements of a calendar year, one list per currency the year's statements touch. */
public final class YearFlows {

    private YearFlows() {
    }

    public static Map<Currency, List<FlowRow>> load(int year, List<StatementOverview> overviews,
            AnalyticsQueryPort analytics) {
        DateRange range = new DateRange(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        Set<Currency> currencies = new LinkedHashSet<>();
        for (StatementOverview overview : overviews) {
            if (!overview.period().from().isAfter(range.to()) && !overview.period().to().isBefore(range.from())) {
                currencies.add(overview.currency());
            }
        }
        Map<Currency, List<FlowRow>> flows = new LinkedHashMap<>();
        for (Currency currency : currencies) {
            flows.put(currency, analytics.findFlowRows(currency, range));
        }
        return flows;
    }

    /** The kind of each account the statements mention. */
    public static Map<java.util.UUID, AccountKind> kinds(List<StatementOverview> overviews) {
        Map<java.util.UUID, AccountKind> kinds = new java.util.HashMap<>();
        for (StatementOverview overview : overviews) {
            kinds.put(overview.accountId(), overview.account().kind());
        }
        return kinds;
    }
}
