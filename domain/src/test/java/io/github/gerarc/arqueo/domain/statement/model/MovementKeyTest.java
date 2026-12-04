package io.github.gerarc.arqueo.domain.statement.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MovementKeyTest {

    private static final LocalDate DAY = LocalDate.of(2026, 5, 9);

    @Test
    void rejectsAnOccurrenceThatIsNotOneBased() {
        assertThatThrownBy(() -> new MovementKey(DAY, BigDecimal.TEN, "COP", "KEY", 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MovementKey(DAY, BigDecimal.TEN, "COP", "KEY", -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void stripsTrailingZerosFromTheAmount() {
        MovementKey key = new MovementKey(DAY, new BigDecimal("12.50"), "COP", "KEY", 1);

        assertThat(key.amount()).isEqualTo(new BigDecimal("12.5"));
        assertThat(key.value()).isEqualTo("2026-05-09|12.5|COP|KEY|1");
    }

    @Test
    void printsWholeAmountsWithoutExponent() {
        MovementKey key = new MovementKey(DAY, new BigDecimal("1E+2"), "COP", "KEY", 1);
        MovementKey written = new MovementKey(DAY, new BigDecimal("100.00"), "COP", "KEY", 1);

        assertThat(key.value()).contains("|100|");
        assertThat(written.value()).isEqualTo(key.value());
    }

    @Test
    void zeroIsCanonicalWhateverItsScale() {
        MovementKey withScale = new MovementKey(DAY, new BigDecimal("0.00"), "COP", "KEY", 1);

        assertThat(withScale.amount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(withScale.value()).contains("|0|");
    }

    @Test
    void negativeAmountsKeepTheSign() {
        MovementKey key = new MovementKey(DAY, new BigDecimal("-40.00"), "COP", "KEY", 2);

        assertThat(key.value()).isEqualTo("2026-05-09|-40|COP|KEY|2");
    }

    @Test
    void rejectsMissingParts() {
        assertThatThrownBy(() -> new MovementKey(null, BigDecimal.ONE, "COP", "KEY", 1))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new MovementKey(DAY, null, "COP", "KEY", 1))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new MovementKey(DAY, BigDecimal.ONE, null, "KEY", 1))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new MovementKey(DAY, BigDecimal.ONE, "COP", null, 1))
                .isInstanceOf(NullPointerException.class);
    }
}
