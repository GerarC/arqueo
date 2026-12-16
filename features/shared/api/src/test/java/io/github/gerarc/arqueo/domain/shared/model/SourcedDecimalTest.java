package io.github.gerarc.arqueo.domain.shared.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SourcedDecimalTest {

    private static final SourceRef SOURCE = new SourceRef("e".repeat(64), 1, 9);

    @Test
    void aSourcedDecimalKeepsItsValueAndItsSourceAndComparesByContent() {
        SourcedDecimal units = new SourcedDecimal(new BigDecimal("12.3456"), SOURCE);

        assertThat(units.value()).isEqualByComparingTo("12.3456");
        assertThat(units.source()).isEqualTo(SOURCE);
        assertThat(units).isEqualTo(new SourcedDecimal(new BigDecimal("12.3456"), SOURCE));
    }

    @Test
    void aMissingValueOrSourceIsRefused() {
        assertThatThrownBy(() -> new SourcedDecimal(null, SOURCE)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new SourcedDecimal(BigDecimal.ONE, null)).isInstanceOf(NullPointerException.class);
    }
}
