package io.github.gerarc.arqueo.application.planning.extension;

import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.data.extension.EntitySource;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.planning.model.BudgetProgress;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.ENTITY_BUDGET;

/** The monthly budgets of every currency, with what was spent against each in the current month. */
public final class BudgetEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_BUDGET, List.of(
            FieldDescriptor.of("id", FieldType.ID),
            FieldDescriptor.of("categoryId", FieldType.ID),
            FieldDescriptor.of("month", FieldType.DATE),
            FieldDescriptor.amount("cap", "currency"),
            FieldDescriptor.amount("spent", "currency"),
            FieldDescriptor.of("currency", FieldType.TEXT),
            FieldDescriptor.of("share", FieldType.DECIMAL),
            FieldDescriptor.of("status", FieldType.ENUM)));

    private final ListBudgetProgressServicePort progress;
    private final GetCoverageReportServicePort coverage;
    private final ClockPort clock;

    public BudgetEntitySource(ListBudgetProgressServicePort progress, GetCoverageReportServicePort coverage,
            ClockPort clock) {
        this.progress = Objects.requireNonNull(progress, "progress");
        this.coverage = Objects.requireNonNull(coverage, "coverage");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        LocalDate today = clock.now().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate first = YearMonth.from(today).atDay(1);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Currency currency : coverage.getCoverageReport().currencies()) {
            for (BudgetProgress budget : progress.listBudgetProgress(
                    new SummaryQuery(currency, new DateRange(first, today))).budgets()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", budget.budget().id().toString());
                row.put("categoryId", budget.budget().categoryId().toString());
                row.put("month", first);
                row.put("cap", budget.budget().monthlyCap().amount());
                row.put("spent", budget.spent().amount());
                row.put("currency", currency.getCurrencyCode());
                row.put("share", budget.share());
                row.put("status", budget.status().name());
                rows.add(row);
            }
        }
        return rows;
    }
}
