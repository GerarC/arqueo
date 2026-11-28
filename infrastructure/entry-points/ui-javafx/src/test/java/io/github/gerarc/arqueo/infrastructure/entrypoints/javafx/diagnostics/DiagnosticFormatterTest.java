package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class DiagnosticFormatterTest {

    @Test
    void masksLongDigitRunsButKeepsAmountsAndDates() {
        assertThat(DiagnosticFormatter.mask("1234567890")).isEqualTo("##########");
        assertThat(DiagnosticFormatter.mask("acct 12345678901 ok")).isEqualTo("acct ########### ok");
        assertThat(DiagnosticFormatter.mask("7,654,321.09")).isEqualTo("7,654,321.09");
        assertThat(DiagnosticFormatter.mask("$1.234.567,89")).isEqualTo("$1.234.567,89");
        assertThat(DiagnosticFormatter.mask("20251031")).isEqualTo("20251031");
        assertThat(DiagnosticFormatter.mask("31/12")).isEqualTo("31/12");
    }

    @Test
    void masksEmailAddresses() {
        assertThat(DiagnosticFormatter.mask("write to jane.doe+x@example.com now"))
                .isEqualTo("write to <email> now");
    }

    @Test
    void formatsALineWithTheCoordinatesOfEachWord() {
        TextLine line = new TextLine(142.04, List.of(
                new TextWord("3/10", 40.0, 142.0, 18.5, 10),
                new TextWord("1,234.56", 400.0, 142.1, 41.2, 10)));

        assertThat(DiagnosticFormatter.formatLine(7, line, true))
                .isEqualTo("L007 y=142.0 | x=40.0(w18.5) \"3/10\" | x=400.0(w41.2) \"1,234.56\"");
    }

    @Test
    void maskingCanBeSwitchedOffWhenFormattingALine() {
        TextLine line = new TextLine(10, List.of(new TextWord("1234567890", 1, 10, 5, 5)));

        assertThat(DiagnosticFormatter.formatLine(1, line, true)).contains("\"##########\"");
        assertThat(DiagnosticFormatter.formatLine(1, line, false)).contains("\"1234567890\"");
    }

    @Test
    void summaryHasNoPageContent() {
        PageContent page = new PageContent(1, 595.0, 842.0, List.of(
                new TextWord("secret", 10, 100, 30, 10), new TextWord("words", 50, 100, 30, 10)));
        ExtractedDocument document = new ExtractedDocument("abcdef0123456789".repeat(4), List.of(page));

        List<String> summary = DiagnosticFormatter.summary(document, 2.0);

        assertThat(summary).containsExactly(
                "sha256=abcdef012345... | pages=1",
                "=== page 1 (595.0 x 842.0) | 2 words | 1 lines ===");
    }

    @Test
    void parsesOptions() {
        PdfExtractionDiagnostic.Options options = PdfExtractionDiagnostic.Options.parse(
                new String[] {"a.pdf", "--page", "3", "--no-mask", "--ytol", "1.5", "--out", "o.txt"});

        assertThat(options.file()).isEqualTo(Path.of("a.pdf"));
        assertThat(options.page()).isEqualTo(3);
        assertThat(options.mask()).isFalse();
        assertThat(options.summary()).isFalse();
        assertThat(options.yTolerance()).isEqualTo(1.5);
        assertThat(options.out()).isEqualTo(Path.of("o.txt"));
    }

    @Test
    void rejectsMissingFileAndUnknownOptions() {
        assertThatThrownBy(() -> PdfExtractionDiagnostic.Options.parse(new String[] {"--summary"}))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PdfExtractionDiagnostic.Options.parse(new String[] {"a.pdf", "--bogus"}))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
