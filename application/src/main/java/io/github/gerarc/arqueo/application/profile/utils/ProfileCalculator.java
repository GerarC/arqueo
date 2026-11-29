package io.github.gerarc.arqueo.application.profile.utils;

import io.github.gerarc.arqueo.application.analytics.utils.FlowClassifier;
import io.github.gerarc.arqueo.application.analytics.utils.SummaryCalculator;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Builds the financial profile from the flow rows and the statements of a currency and range. Pure. */
public final class ProfileCalculator {

    /** The movement types that are the cost of having and using financial products. */
    public static final Set<TransactionType> COST_TYPES = Set.of(TransactionType.WITHHOLDING_TAX,
            TransactionType.FINANCIAL_TRANSACTION_TAX, TransactionType.MANAGEMENT_FEE, TransactionType.COMMISSION,
            TransactionType.CARD_INTEREST);

    private static final int FRACTION_SCALE = 4;

    private ProfileCalculator() {
    }

    public static FinancialProfile calculate(SummaryQuery query, List<FlowRow> rows,
            List<StatementOverview> overviews) {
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
                average, byCategory(expenses, spent, zero), costLines, totalCosts,
                NetWorthCalculator.calculate(query, overviews));
    }

    private static List<CategorySpend> byCategory(List<FlowRow> expenses, Money spent, Money zero) {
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
