package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.NuAmounts.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.NuAmounts.Sign;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Amounts as the Nu statement prints them: optional sign in front of the dollar symbol, Colombian number. */
class NuAmountsTest {

    @Test
    void parsesAPlusSignedAmountWithThousandsAndDecimals() {
        Parsed amount = NuAmounts.parse("+$1.234,56");

        assertThat(amount.sign()).isEqualTo(Sign.PLUS);
        assertThat(amount.magnitude()).isEqualByComparingTo(new BigDecimal("1234.56"));
        assertThat(amount.isZero()).isFalse();
        assertThat(amount.signed()).isEqualByComparingTo(new BigDecimal("1234.56"));
    }

    @Test
    void parsesAMinusSignedAmountBelowOneAndAppliesTheSignInSigned() {
        Parsed amount = NuAmounts.parse("-$0,50");

        assertThat(amount.sign()).isEqualTo(Sign.MINUS);
        assertThat(amount.magnitude()).isEqualByComparingTo(new BigDecimal("0.50"));
        assertThat(amount.signed()).isEqualByComparingTo(new BigDecimal("-0.50"));
    }

    @Test
    void parsesAnUnsignedZeroAmountAsZeroWithoutSign() {
        Parsed amount = NuAmounts.parse("$0,00");

        assertThat(amount.sign()).isEqualTo(Sign.NONE);
        assertThat(amount.isZero()).isTrue();
        assertThat(amount.signed()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void parsesAnUnsignedAmountAsPositive() {
        Parsed amount = NuAmounts.parse("$2.418.560,40");

        assertThat(amount.sign()).isEqualTo(Sign.NONE);
        assertThat(amount.signed()).isEqualByComparingTo(new BigDecimal("2418560.40"));
    }

    @Test
    void acceptsTheSameShapesThatItParses() {
        assertThat(NuAmounts.matches("+$1.234,56")).isTrue();
        assertThat(NuAmounts.matches("-$0,50")).isTrue();
        assertThat(NuAmounts.matches("$0,00")).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"$-1,00", "+1,00", "1.234,56", "+$1,234.56", "+$1.234,56x", "+-$1,00", "", "$", "abc"})
    void rejectsTextThatIsNotANuAmount(String text) {
        assertThat(NuAmounts.matches(text)).as("matches(%s)", text).isFalse();
        assertThatThrownBy(() -> NuAmounts.parse(text)).as("parse(%s)", text)
                .isInstanceOf(IllegalArgumentException.class);
    }
}
