package io.github.gerarc.arqueo.domain.extraction.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NumberedLineTest {

    private static final TextLine LINE = new TextLine(100, List.of(new TextWord("ALPHA", 40, 100, 20, 10)));

    @Test
    void keepsPageNumberAndText() {
        NumberedLine line = new NumberedLine(3, 12, LINE);

        assertThat(line.page()).isEqualTo(3);
        assertThat(line.number()).isEqualTo(12);
        assertThat(line.text()).isEqualTo(LINE);
    }

    @Test
    void rejectsPageBelowOne() {
        assertThatThrownBy(() -> new NumberedLine(0, 1, LINE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new NumberedLine(-1, 1, LINE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsLineNumberBelowOne() {
        assertThatThrownBy(() -> new NumberedLine(1, 0, LINE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new NumberedLine(1, -5, LINE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullText() {
        assertThatThrownBy(() -> new NumberedLine(1, 1, null))
                .isInstanceOf(NullPointerException.class);
    }
}
