package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.planning.model.CategoryChange;
import io.github.gerarc.arqueo.domain.planning.model.MoneyChange;
import io.github.gerarc.arqueo.domain.planning.model.SpendingDriver;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SpendingDriverCalculatorTest {

    private static final UUID FOOD = UUID.randomUUID();

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    private static FlowRow row(String description, String amount, boolean internal) {
        return new FlowRow(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2025, 3, 1), cop(amount),
                TransactionType.PURCHASE, internal, description, Optional.of(FOOD));
    }

    @Test
    void groupsByDescriptionBiggestChangeFirstAndLeavesOutInternalTransfers() {
        CategoryChange food = new CategoryChange(Optional.of(FOOD),
                new MoneyChange(cop("70"), cop("40"), cop("30"), Optional.empty()));

        List<SpendingDriver> drivers = SpendingDriverCalculator.explain(List.of(food),
                List.of(row("Cafe Uno", "-20", false), row("CAFE UNO", "-30", false), row("Pan", "-20", false),
                        row("Own account", "-500", true)),
                List.of(row("Pan", "-40", false))).getFirst().drivers();

        assertThat(drivers).extracting(SpendingDriver::description).containsExactly("Cafe Uno", "Pan");
        assertThat(drivers.get(0).currentCount()).isEqualTo(2);
        assertThat(drivers.get(0).difference()).isEqualTo(cop("50"));
        assertThat(drivers.get(1).difference()).isEqualTo(cop("-20"));
    }
}
