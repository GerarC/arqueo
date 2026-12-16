package io.github.gerarc.arqueo.domain.shared.utils;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AmountParserTest {

    private static final Locale US = Locale.US;
    private static final Locale COLOMBIA = Locale.of("es", "CO");

    @Test
    void parsesGroupedAmountsInUsStyle() {
        assertThat(AmountParser.parse("7,654,321.09", US)).isEqualByComparingTo("7654321.09");
        assertThat(AmountParser.parse("-4,321,098.76", US)).isEqualByComparingTo("-4321098.76");
        assertThat(AmountParser.parse("123,456", US)).isEqualByComparingTo("123456");
    }

    @Test
    void parsesAmountsWithoutIntegerDigits() {
        assertThat(AmountParser.parse(".06", US)).isEqualByComparingTo("0.06");
        assertThat(AmountParser.parse("-.02", US)).isEqualByComparingTo("-0.02");
        assertThat(AmountParser.parse(".00", US)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void parsesAmountsInColombianStyleWhenTheDocumentUsesIt() {
        assertThat(AmountParser.parse("1.234.567,89", COLOMBIA)).isEqualByComparingTo("1234567.89");
        assertThat(AmountParser.parse("-45,60", COLOMBIA)).isEqualByComparingTo("-45.60");
    }

    @Test
    void theLocaleDecidesWhichSeparatorIsWhich() {
        assertThat(AmountParser.isAmount("1.234,56", US)).isFalse();
        assertThat(AmountParser.isAmount("1,234.56", COLOMBIA)).isFalse();
    }

    @Test
    void rejectsTextThatIsNotAnAmount() {
        for (String text : new String[] {"", "-", ".", "abc", "12a", "1,23,456.00", "1,2345.00", "$1,234.00",
                "1,234.56 ", "31/12", "P11"}) {
            assertThat(AmountParser.isAmount(text, US)).as(text).isFalse();
        }
        assertThatThrownBy(() -> AmountParser.parse("abc", US))
                .isInstanceOfSatisfying(DomainException.class,
                        e -> assertThat(e.code()).isEqualTo("parse.invalidAmount"));
    }
}
