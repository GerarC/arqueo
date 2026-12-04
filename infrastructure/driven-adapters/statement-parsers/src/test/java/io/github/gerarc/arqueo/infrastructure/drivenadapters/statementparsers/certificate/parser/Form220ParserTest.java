package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.parser;

import io.github.gerarc.arqueo.domain.certificate.exception.IncomeCertificateException;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The certificate is built word by word with invented figures: nothing of a real certificate is kept. */
class Form220ParserTest {

    private static final String SHA = "b".repeat(64);
    private final Form220Parser parser = new Form220Parser();

    private static void word(List<TextWord> words, String text, double x, double y) {
        words.add(new TextWord(text, x, y, 6, 8));
    }

    /** A page with a title, the year, the period and the given boxes (value null prints a dash). */
    private static ExtractedDocument certificate(String title, String grossBox52, String... boxes) {
        List<TextWord> words = new ArrayList<>();
        double y = 20;
        for (String part : title.split(" ")) {
            word(words, part, 100 + 10 * words.size(), y);
        }
        y += 8;
        word(words, "gravable", 250, y);
        word(words, "2031", 290, y);
        y += 20;
        word(words, "DE:", 40, y);
        word(words, "2031", 80, y);
        word(words, "3", 95, y);
        word(words, "1", 105, y);
        word(words, "A:", 135, y);
        word(words, "2031", 160, y);
        word(words, "12", 178, y);
        word(words, "31", 188, y);
        // the words "Sume 36 a 51" are printed in another column and must not be taken for a box
        y += 10;
        word(words, "36", 125.4, y);
        for (int i = 0; i + 1 < boxes.length; i += 2) {
            y += 10;
            word(words, boxes[i], 460.6, y);
            String value = boxes[i + 1];
            if (value == null) {
                word(words, "-", 559, y);
            } else {
                word(words, "$", 530, y);
                word(words, value, 535, y);
            }
        }
        y += 10;
        word(words, "52", 460.6, y);
        word(words, "$", 530, y);
        word(words, grossBox52, 535, y);
        return new ExtractedDocument(SHA, List.of(new PageContent(1, 595, 842, words)));
    }

    private static final String TITLE = "Certificado de Ingresos y Retenciones por Rentas de Trabajo y de Pensiones";

    @Test
    void readsYearPeriodAndBoxesAndKeepsADashApartFromZero() {
        ExtractedDocument document = certificate(TITLE, "1.500", "36", "1.000", "37", "0", "40", null, "46", "500",
                "53", "40", "60", "7");

        IncomeCertificate read = parser.parse(document);

        assertThat(parser.supports(document)).isTrue();
        assertThat(read.year()).isEqualTo(2031);
        assertThat(read.from()).isEqualTo(LocalDate.of(2031, 3, 1));
        assertThat(read.to()).isEqualTo(LocalDate.of(2031, 12, 31));
        assertThat(read.box(36)).contains(new BigDecimal("1000"));
        assertThat(read.box(37)).contains(BigDecimal.ZERO);
        assertThat(read.box(40)).isEmpty();
        assertThat(read.box(52)).contains(new BigDecimal("1500"));
        assertThat(read.box(60)).contains(new BigDecimal("7"));
        assertThat(read.fileSha256()).isEqualTo(SHA);
    }

    @Test
    void aTotalThatDoesNotAddUpRejectsTheCertificate() {
        ExtractedDocument document = certificate(TITLE, "1.501", "36", "1.000", "46", "500");

        assertThatThrownBy(() -> parser.parse(document)).isInstanceOf(IncomeCertificateException.class)
                .hasMessageContaining("totalMismatch");
    }

    @Test
    void anotherDocumentIsNotSupportedAndAMissingPeriodIsUnreadable() {
        assertThat(parser.supports(certificate("Extracto de cuenta de ahorros", "0"))).isFalse();

        ExtractedDocument noPeriod = new ExtractedDocument(SHA, List.of(new PageContent(1, 595, 842,
                List.of(new TextWord("gravable", 250, 28, 6, 8), new TextWord("2031", 290, 28, 6, 8)))));
        assertThatThrownBy(() -> parser.parse(noPeriod)).isInstanceOf(IncomeCertificateException.class)
                .hasMessageContaining("unreadable");
    }
}
