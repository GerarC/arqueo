package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.MovementTotals;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MovementTotalsCalculatorTest {

    private static final String SHA = "e".repeat(64);

    private static MovementView movement(String amount, String currency) {
        return new MovementView(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2025, 5, 5),
                Money.of(amount, currency), "Synthetic", Optional.empty(), List.of(new SourceRef(SHA, 1, 1)));
    }

    @Test
    void totalsArePerCurrencyAndSortedByCodeWithoutMixingCurrencies() {
        List<MovementTotals> totals = MovementTotalsCalculator.of(List.of(
                movement("100.00", "USD"), movement("-40.00", "COP"), movement("60.00", "COP")));

        assertThat(totals).extracting(total -> total.currency().getCurrencyCode()).containsExactly("COP", "USD");
        MovementTotals cop = totals.get(0);
        assertThat(cop.count()).isEqualTo(2);
        assertThat(cop.inflows()).isEqualByComparingTo("60");
        assertThat(cop.outflows()).isEqualByComparingTo("-40");
        assertThat(cop.net()).isEqualByComparingTo("20");
        assertThat(totals.get(1).net()).isEqualByComparingTo("100");
    }
}
