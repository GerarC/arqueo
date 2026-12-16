package io.github.gerarc.arqueo.domain.profile.utils;

import io.github.gerarc.arqueo.domain.analytics.utils.FlowClassifier;
import io.github.gerarc.arqueo.domain.analytics.utils.SummaryCalculator;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.profile.model.CategorySpend;
import io.github.gerarc.arqueo.domain.profile.model.CostLine;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

import static io.github.gerarc.arqueo.domain.profile.utils.constants.ProfileCalculatorConstants.COST_TYPES;
import static io.github.gerarc.arqueo.domain.profile.utils.constants.ProfileCalculatorConstants.FRACTION_SCALE;

/** Builds the financial profile from the flow rows and the statements of a currency and range. Pure. */
public final class ProfileCalculator {

    private ProfileCalculator() {
    }

    public static FinancialProfile calculate(SummaryQuery query, List<FlowRow> rows,
            List<StatementOverview> overviews) {
        return calculate(query, rows, overviews, query.range().to());
    }

    /**
     * Like the version without the date, but the net worth is carried forward only up to {@code netWorthEnd}: a range
     * that has no end ("everything") reaches the year 2100, and a position is not drawn for months that have not come.
     */
    public static FinancialProfile calculate(SummaryQuery query, List<FlowRow> rows,
            List<StatementOverview> overviews, LocalDate netWorthEnd) {
        Money zero = Money.zero(query.currency());
        SummaryReport summary = SummaryCalculator.calculate(query, rows);
        Money spent = summary.totals().expense().negate();

        List<FlowRow> expenses = rows.stream().filter(row -> FlowClassifier.classify(row) == FlowKind.EXPENSE)
                .toList();
        Money average = summary.monthly().isEmpty() ? zero : new Money(spent.amount()
                .divide(BigDecimal.valueOf(summary.monthly().size()), query.currency().getDefaultFractionDigits(),
                        RoundingMode.HALF_UP), query.currency());

        Map<TransactionType, Money> costs = new EnumMap<>(TransactionType.class);
        for (FlowRow row : expenses) {
            if (COST_TYPES.contains(row.type())) {
                costs.merge(row.type(), row.amount().negate(), Money::plus);
            }
        }
        List<CostLine> costLines = costs.entrySet().stream().map(e -> new CostLine(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing((CostLine line) -> line.amount().amount()).reversed()).toList();
        Money totalCosts = costLines.stream().map(CostLine::amount).reduce(zero, Money::plus);

        return new FinancialProfile(query.currency(), query.range(), summary.totals(), summary.savingsRate(),
                average, byCategory(expenses, spent), costLines, totalCosts,
                NetWorthCalculator.calculate(withEnd(query, netWorthEnd), overviews));
    }

    private static SummaryQuery withEnd(SummaryQuery query, LocalDate end) {
        DateRange range = query.range();
        if (!end.isBefore(range.to()) || end.isBefore(range.from())) {
            return query;
        }
        return new SummaryQuery(query.currency(), new DateRange(range.from(), end), query.accounts());
    }

    private static List<CategorySpend> byCategory(List<FlowRow> expenses, Money spent) {
        Map<Optional<UUID>, Money> sums = new LinkedHashMap<>();
        for (FlowRow row : expenses) {
            sums.merge(row.categoryId(), row.amount().negate(), Money::plus);
        }
        List<CategorySpend> result = new ArrayList<>();
        sums.forEach((category, amount) -> {
            BigDecimal share = spent.amount().signum() <= 0 ? BigDecimal.ZERO
                    : amount.amount().divide(spent.amount(), FRACTION_SCALE, RoundingMode.HALF_UP);
            result.add(new CategorySpend(category, amount, share));
        });
        result.sort(Comparator.comparing((CategorySpend c) -> c.amount().amount()).reversed());
        return result;
    }
}
