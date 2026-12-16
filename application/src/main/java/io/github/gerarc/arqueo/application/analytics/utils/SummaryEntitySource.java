package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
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
import java.util.Set;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_SUMMARY;
import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.EARLIEST_DAY;
import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.LATEST_DAY;

/**
 * A read-only dataset: the income, expense and net of every month and currency, as the summary view counts them
 * (internal transfers count as neither). One row per month and currency.
 */
public final class SummaryEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_SUMMARY, List.of(
            FieldDescriptor.of("month", FieldType.DATE),
            FieldDescriptor.of("currency", FieldType.TEXT),
            FieldDescriptor.amount("income", "currency"),
            FieldDescriptor.amount("expense", "currency"),
            FieldDescriptor.amount("net", "currency")));

    private final GetSummaryReportServicePort summary;
    private final Supplier<Set<Currency>> currencies;

    public SummaryEntitySource(GetSummaryReportServicePort summary, Supplier<Set<Currency>> currencies) {
        this.summary = Objects.requireNonNull(summary, "summary");
        this.currencies = Objects.requireNonNull(currencies, "currencies");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Currency currency : currencies.get()) {
            for (MonthlyFlow flow : summary.getSummaryReport(new SummaryQuery(currency,
                    new io.github.gerarc.arqueo.domain.shared.model.DateRange(EARLIEST_DAY, LATEST_DAY))).monthly()) {
                Map<String, Object> row = new HashMap<>();
                row.put("month", flow.month().atDay(1));
                row.put("currency", currency.getCurrencyCode());
                row.put("income", flow.totals().income().amount());
                row.put("expense", flow.totals().expense().amount());
                row.put("net", flow.totals().net().amount());
                rows.add(row);
            }
        }
        return rows;
    }
}
