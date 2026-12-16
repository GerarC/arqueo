package io.github.gerarc.arqueo.domain.extraction.utils;

import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LineGrouperTest {

    private static TextWord word(String text, double x, double y) {
        return new TextWord(text, x, y, 20, 10);
    }

    @Test
    void groupsWordsWithSlightlyDifferentYIntoTheSameLine() {
        List<TextWord> words = List.of(
                word("1,234.56", 400, 100.8),
                word("3/10", 40, 100.0),
                word("PAYMENT", 90, 100.4));

        List<TextLine> lines = LineGrouper.group(words, 2.0);

        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).words()).extracting(TextWord::text)
                .containsExactly("3/10", "PAYMENT", "1,234.56");
    }

    @Test
    void separatesLinesAndOrdersThemTopToBottom() {
        List<TextWord> words = List.of(
                word("second", 40, 120),
                word("first", 40, 100),
                word("third", 40, 140));

        List<TextLine> lines = LineGrouper.group(words, 2.0);

        assertThat(lines).extracting(line -> line.words().get(0).text())
                .containsExactly("first", "second", "third");
        assertThat(lines).extracting(TextLine::y).containsExactly(100.0, 120.0, 140.0);
    }

    @Test
    void wordsFartherThanTheToleranceStartANewLine() {
        List<TextWord> words = List.of(word("a", 10, 100), word("b", 50, 103));

        assertThat(LineGrouper.group(words, 2.0)).hasSize(2);
        assertThat(LineGrouper.group(words, 3.0)).hasSize(1);
    }

    @Test
    void emptyInputGivesNoLines() {
        assertThat(LineGrouper.group(List.of(), 2.0)).isEmpty();
    }

    @Test
    void negativeToleranceIsRejected() {
        assertThatThrownBy(() -> LineGrouper.group(List.of(), -1)).isInstanceOf(IllegalArgumentException.class);
    }
}
