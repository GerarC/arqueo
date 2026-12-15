package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.model.BudgetProgress;
import io.github.gerarc.arqueo.domain.planning.model.BudgetStatus;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** The status thresholds of a budget and what counts as spending against it (synthetic figures only). */
class BudgetCalculatorTest {

    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000007");
    private static final UUID FOOD = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final Budget CAP_1000 = new Budget(UUID.randomUUID(), FOOD, Money.of("1000", "COP"));

    private static BudgetProgress status(String spent) {
        return BudgetCalculator.evaluate(CAP_1000, new BigDecimal(spent));
    }

    private static FlowRow row(String amount, TransactionType type, UUID category, boolean internal) {
        return new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.of(2031, 3, 10), Money.of(amount, "COP"), type,
                internal, "synthetic", Optional.ofNullable(category));
    }

    @Test
    void justBelowEightyPercentIsOkAndEightyPercentIsAnAlert() {
        assertThat(status("799").status()).isEqualTo(BudgetStatus.OK);
        assertThat(status("800").status()).isEqualTo(BudgetStatus.ALERT);
    }

    @Test
    void exactlyTheCapIsStillAnAlertAndAnythingAboveIsExceeded() {
        assertThat(status("1000").status()).isEqualTo(BudgetStatus.ALERT);
        assertThat(status("1000.01").status()).isEqualTo(BudgetStatus.EXCEEDED);
        assertThat(status("1500").share()).isEqualByComparingTo("1.5");
    }

    @Test
    void aMonthWithoutSpendingInTheCategoryIsOkWithZeroSpent() {
        List<BudgetProgress> progress = BudgetCalculator.progress(List.of(CAP_1000), List.of());

        assertThat(progress).singleElement().satisfies(item -> {
            assertThat(item.status()).isEqualTo(BudgetStatus.OK);
            assertThat(item.spent().amount()).isEqualByComparingTo("0");
        });
    }

    @Test
    void onlyExpensesOfTheCategoryCountAndTheMostUsedBudgetComesFirst() {
        UUID travel = UUID.fromString("00000000-0000-0000-0000-0000000000a2");
        Budget travelCap = new Budget(UUID.randomUUID(), travel, Money.of("100", "COP"));
        List<FlowRow> rows = List.of(
                row("-300", TransactionType.PURCHASE, FOOD, false),
                row("-200", TransactionType.PURCHASE, FOOD, false),
                row("-90", TransactionType.PURCHASE, travel, false),
                row("-5000", TransactionType.INTERNAL_TRANSFER, FOOD, true),
                row("-700", TransactionType.CARD_PAYMENT, FOOD, false),
                row("900", TransactionType.PAYROLL_INCOME, FOOD, false),
                row("-40", TransactionType.PURCHASE, null, false));

        List<BudgetProgress> progress = BudgetCalculator.progress(List.of(CAP_1000, travelCap), rows);

        assertThat(progress).extracting(item -> item.budget().categoryId()).containsExactly(travel, FOOD);
        assertThat(progress.get(0).spent().amount()).isEqualByComparingTo("90");
        assertThat(progress.get(1).spent().amount()).isEqualByComparingTo("500");
    }
}
