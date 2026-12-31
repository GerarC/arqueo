package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SmallSpending;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented purchases. */
class SmallSpendingTest {

    private static FlowRow row(String name, String amount, TransactionType type) {
        return new FlowRow(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2031, 1, 5), Money.of(amount, "USD"),
                type, false, name);
    }

    @Test
    void onlyPurchasesUpToTheLimitAreSmall() {
        SmallSpending found = SmallSpendingCalculator.calculate(List.of(
                row("Coffee", "-3.00", TransactionType.PURCHASE),
                row("Coffee", "-5.00", TransactionType.PURCHASE),
                row("Rent", "-92.00", TransactionType.PURCHASE),
                row("Fee", "-1.00", TransactionType.MANAGEMENT_FEE)), Money.of("5.00", "USD"));

        assertThat(found.count()).isEqualTo(2);
        assertThat(found.total()).isEqualTo(Money.of("8.00", "USD"));
        assertThat(found.spending()).isEqualTo(Money.of("101.00", "USD"));
    }
}
