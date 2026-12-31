package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SmallSpendGroup;
import io.github.gerarc.arqueo.domain.analytics.model.SmallSpending;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.util.Comparator;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/** Adds up the purchases up to a limit. Fees and taxes are not purchases. Pure. */
public final class SmallSpendingCalculator {

    private SmallSpendingCalculator() {
    }

    public static SmallSpending calculate(List<FlowRow> rows, Money limit) {
        Currency currency = limit.currency();
        Money spending = Money.zero(currency);
        Money total = Money.zero(currency);
        int count = 0;
        Map<String, List<FlowRow>> groups = new LinkedHashMap<>();
        for (FlowRow row : rows) {
            if (row.kind() != FlowKind.EXPENSE || row.amount().signum() == 0) {
                continue;
            }
            Money spent = row.amount().negate();
            spending = spending.plus(spent);
            if (spent.signum() > 0 && spent.compareTo(limit) <= 0 && purchase(row.type())) {
                total = total.plus(spent);
                count++;
                groups.computeIfAbsent(RecurringCalculator.key(row), _ -> new ArrayList<>()).add(row);
            }
        }
        List<SmallSpendGroup> found = groups.values().stream()
                .map(group -> new SmallSpendGroup(group.getLast().description(), group.size(), group.stream()
                        .map(row -> row.amount().negate()).reduce(Money.zero(currency), Money::plus)))
                .sorted(Comparator.comparing(SmallSpendGroup::total).reversed()
                        .thenComparing(SmallSpendGroup::description))
                .toList();
        return new SmallSpending(count, total, spending, found);
    }

    private static boolean purchase(TransactionType type) {
        return switch (type) {
            case WITHHOLDING_TAX, FINANCIAL_TRANSACTION_TAX, MANAGEMENT_FEE, COMMISSION, CARD_INTEREST -> false;
            default -> true;
        };
    }
}
