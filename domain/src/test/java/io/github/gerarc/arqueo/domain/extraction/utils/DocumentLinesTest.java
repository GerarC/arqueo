package io.github.gerarc.arqueo.domain.extraction.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import java.util.List;
import org.junit.jupiter.api.Test;

class DocumentLinesTest {

    private static final double WIDTH = 612;
    private static final double HEIGHT = 792;

    private static TextWord word(String text, double x, double y) {
        return new TextWord(text, x, y, 20, 10);
    }

    private static PageContent page(int number, TextWord... words) {
        return new PageContent(number, WIDTH, HEIGHT, List.of(words));
    }

    @Test
    void lineNumbersAreOneBasedAndRestartOnEveryPage() {
        ExtractedDocument document = new ExtractedDocument("a".repeat(64), List.of(
                page(1, word("ALPHA", 40, 100), word("BETA", 40, 120), word("GAMMA", 40, 140)),
                page(2, word("DELTA", 40, 100), word("EPSILON", 40, 120))));

        List<NumberedLine> lines = DocumentLines.of(document);

        assertThat(lines).extracting(NumberedLine::page, NumberedLine::number)
                .containsExactly(
                        tuple(1, 1),
                        tuple(1, 2),
                        tuple(1, 3),
                        tuple(2, 1),
                        tuple(2, 2));
    }

    @Test
    void everyNumberedLineCarriesThePageItCameFrom() {
        PageContent second = page(7, word("ZETA", 40, 100));

        List<NumberedLine> lines = DocumentLines.ofPage(second);

        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).page()).isEqualTo(7);
        assertThat(lines.get(0).number()).isEqualTo(1);
    }

    @Test
    void linesAndTheirOrderAreExactlyWhatLineGrouperProducesForThePage() {
        // Deliberately unsorted input with words on nearly the same baseline.
        List<TextWord> words = List.of(
                word("second", 200, 121),
                word("first", 40, 100),
                word("PAGE", 40, 140.5),
                word("first-right", 300, 100.8),
                word("second-left", 40, 120));
        PageContent page = new PageContent(1, WIDTH, HEIGHT, words);

        List<NumberedLine> numbered = DocumentLines.ofPage(page);
        List<TextLine> expected = LineGrouper.group(words);

        assertThat(numbered).hasSameSizeAs(expected);
        for (int i = 0; i < expected.size(); i++) {
            assertThat(numbered.get(i).number()).isEqualTo(i + 1);
            assertThat(numbered.get(i).text()).isEqualTo(expected.get(i));
        }
    }

    @Test
    void pageWithoutWordsHasNoLines() {
        assertThat(DocumentLines.ofPage(new PageContent(1, WIDTH, HEIGHT, List.of()))).isEmpty();
    }

    @Test
    void documentWithoutPagesHasNoLines() {
        assertThat(DocumentLines.of(new ExtractedDocument("b".repeat(64), List.of()))).isEmpty();
    }

    @Test
    void documentLinesConcatenatePagesInDocumentOrder() {
        PageContent first = page(1, word("ONE", 40, 100), word("TWO", 40, 130));
        PageContent second = page(2, word("THREE", 40, 100));
        ExtractedDocument document = new ExtractedDocument("c".repeat(64), List.of(first, second));

        List<NumberedLine> lines = DocumentLines.of(document);

        assertThat(lines).isEqualTo(
                List.of(
                        DocumentLines.ofPage(first).get(0),
                        DocumentLines.ofPage(first).get(1),
                        DocumentLines.ofPage(second).get(0)));
    }

    @Test
    void keyIgnoresAccentsCaseSpacesAndPunctuationAcrossWords() {
        TextLine line = new TextLine(100, List.of(word("PÁGINA:", 40, 100), word("2", 90, 100)));

        assertThat(DocumentLines.key(line)).isEqualTo("PAGINA2");
    }

    @Test
    void keyOfMixedCaseLineWithStrayPunctuationIsStable() {
        TextLine line = new TextLine(100, List.of(word("Código", 40, 100), word("  x.", 90, 100)));

        assertThat(DocumentLines.key(line)).isEqualTo("CODIGOX");
    }
}
