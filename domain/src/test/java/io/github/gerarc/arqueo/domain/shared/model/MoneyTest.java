package io.github.gerarc.arqueo.domain.shared.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void scaleFollowsTheCurrency() {
        assertThat(Money.of("5", "COP").amount().scale()).isEqualTo(2);
        assertThat(Money.of("5.10", "USD").amount()).isEqualTo(new BigDecimal("5.10"));
    }

    @Test
    void equalAmountsWrittenDifferentlyAreEqual() {
        assertThat(Money.of("5", "COP")).isEqualTo(Money.of("5.00", "COP"));
    }

    @Test
    void rejectsMoreDecimalsThanTheCurrencyAllows() {
        assertThatThrownBy(() -> Money.of("1.234", "COP")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void addsSubtractsAndNegatesInTheSameCurrency() {
        Money ten = Money.of("10.00", "COP");
        Money three = Money.of("3.50", "COP");

        assertThat(ten.plus(three)).isEqualTo(Money.of("13.50", "COP"));
        assertThat(ten.minus(three)).isEqualTo(Money.of("6.50", "COP"));
        assertThat(three.negate()).isEqualTo(Money.of("-3.50", "COP"));
        assertThat(three.negate().signum()).isEqualTo(-1);
        assertThat(Money.zero(Currency.getInstance("COP")).signum()).isZero();
    }

    @Test
    void refusesToMixCurrencies() {
        assertThatThrownBy(() -> Money.of("1", "COP").plus(Money.of("1", "USD")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
