package io.github.gerarc.arqueo.application.planning.usecase;

import io.github.gerarc.arqueo.domain.analytics.api.ListFlowRowsServicePort;
import io.github.gerarc.arqueo.application.planning.utils.BudgetCalculator;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.model.BudgetReport;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetQueryPort;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

/**
 * Evaluates the budgets of the currency on the latest month of the range: from the first day of the month of the
 * range's end (or the start of the range, if later) to the end of the range.
 */
public final class ListBudgetProgressUseCase implements ListBudgetProgressServicePort {

    private final BudgetQueryPort budgets;
    private final ListFlowRowsServicePort analytics;

    public ListBudgetProgressUseCase(BudgetQueryPort budgets, ListFlowRowsServicePort analytics) {
        this.budgets = Objects.requireNonNull(budgets, "budgets");
        this.analytics = Objects.requireNonNull(analytics, "analytics");
    }

    @Override
    public BudgetReport listBudgetProgress(SummaryQuery query) {
        Objects.requireNonNull(query, "query");
        YearMonth month = YearMonth.from(query.range().to());
        List<Budget> found = budgets.findAll(query.currency());
        if (found.isEmpty()) {
            return new BudgetReport(query.currency(), month, List.of());
        }
        LocalDate from = month.atDay(1).isBefore(query.range().from()) ? query.range().from() : month.atDay(1);
        List<FlowRow> rows = analytics.listFlowRows(query.currency(), new DateRange(from, query.range().to()))
                .stream().filter(row -> query.includes(row.accountId())).toList();
        return new BudgetReport(query.currency(), month, BudgetCalculator.progress(found, rows));
    }
}
