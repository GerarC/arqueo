package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException.Reason;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.utils.LineGrouper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Uses synthetic PDFs generated on the fly with made-up content and a made-up password. */
class PdfBoxTextExtractorTest {

    private static final String TEST_PASSWORD = "synthetic-test-password";
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();

    private final PdfBoxTextExtractor extractor = new PdfBoxTextExtractor();

    @TempDir
    Path tempDir;

    /** Test double that records how the extractor uses it. */
    private static final class RecordingProvider implements PdfPasswordProvider {
        private final List<String> candidates;
        private final List<String> answers;
        private final List<String> accepted = new ArrayList<>();
        private int askCount;

        RecordingProvider(List<String> candidates, List<String> answers) {
            this.candidates = candidates;
            this.answers = new ArrayList<>(answers);
        }

        @Override
        public List<char[]> candidates() {
            return candidates.stream().map(String::toCharArray).toList();
        }

        @Override
        public Optional<char[]> ask(Path file) {
            askCount++;
            return answers.isEmpty() ? Optional.empty() : Optional.of(answers.remove(0).toCharArray());
        }

        @Override
        public void accepted(char[] password) {
            accepted.add(new String(password));
        }
    }

    @Test
    void extractsWordsWithCoordinatesAndRebuildsColumnsByX() throws IOException {
        Path pdf = createStatementPdf(false);

        ExtractedDocument document = extractor.extract(pdf, PdfPasswordProvider.none());

        assertThat(document.pages()).hasSize(1);
        PageContent page = document.pages().get(0);
        assertThat(page.pageNumber()).isEqualTo(1);
        assertThat(page.width()).isCloseTo(PDRectangle.A4.getWidth(), within(0.5));
        assertThat(page.height()).isCloseTo(PAGE_HEIGHT, within(0.5));

        List<TextLine> lines = LineGrouper.group(page.words(), 2.0);
        assertThat(lines).hasSize(2);

        TextLine row = lines.get(1);
        assertThat(row.words()).extracting(TextWord::text)
                .containsExactly("3/10", "SAMPLE", "DEPOSIT", "1,234.56", "9,876.54");
        assertThat(row.words().get(0).x()).isCloseTo(40, within(1.0));
        assertThat(row.words().get(1).x()).isCloseTo(90, within(1.0));
        assertThat(row.words().get(3).x()).isCloseTo(400, within(1.0));
        assertThat(row.words().get(4).x()).isCloseTo(480, within(1.0));
        // y is measured from the top of the page: baseline 700 from the bottom -> ~142 from the top
        assertThat(row.y()).isCloseTo(PAGE_HEIGHT - 700, within(1.5));
        assertThat(row.words().get(3).width()).isGreaterThan(20);
        assertThat(lines.get(0).y()).isLessThan(row.y());
    }

    @Test
    void unprotectedFileIsOpenedWithoutTouchingThePasswordProvider() throws IOException {
        Path pdf = createStatementPdf(false);
        RecordingProvider provider = new RecordingProvider(List.of(TEST_PASSWORD), List.of());

        extractor.extract(pdf, provider);

        assertThat(provider.accepted).isEmpty();
        assertThat(provider.askCount).isZero();
    }

    @Test
    void protectedFileIsOpenedWithACandidateAndTheProviderIsTold() throws IOException {
        Path pdf = createStatementPdf(true);
        RecordingProvider provider = new RecordingProvider(List.of("wrong-one", TEST_PASSWORD), List.of());

        ExtractedDocument document = extractor.extract(pdf, provider);

        assertThat(document.pages().get(0).words()).extracting(TextWord::text).contains("DEPOSIT");
        assertThat(provider.accepted).containsExactly(TEST_PASSWORD);
        assertThat(provider.askCount).isZero();
    }

    @Test
    void asksTheUserWhenNoCandidateWorks() throws IOException {
        Path pdf = createStatementPdf(true);
        RecordingProvider provider = new RecordingProvider(List.of("wrong-one"), List.of("also-wrong", TEST_PASSWORD));

        extractor.extract(pdf, provider);

        assertThat(provider.askCount).isEqualTo(2);
        assertThat(provider.accepted).containsExactly(TEST_PASSWORD);
    }

    @Test
    void reportsWrongPasswordWhenPasswordsWereTriedButNoneWorked() throws IOException {
        Path pdf = createStatementPdf(true);
        RecordingProvider provider = new RecordingProvider(List.of("wrong-one"), List.of());

        assertThatThrownBy(() -> extractor.extract(pdf, provider))
                .isInstanceOfSatisfying(PdfExtractionException.class,
                        e -> assertThat(e.reason()).isEqualTo(Reason.WRONG_PASSWORD));
        assertThat(provider.accepted).isEmpty();
    }

    @Test
    void reportsPasswordRequiredWhenThereIsNoPasswordAtAll() throws IOException {
        Path pdf = createStatementPdf(true);

        assertThatThrownBy(() -> extractor.extract(pdf, PdfPasswordProvider.none()))
                .isInstanceOfSatisfying(PdfExtractionException.class, e -> {
                    assertThat(e.reason()).isEqualTo(Reason.PASSWORD_REQUIRED);
                    assertThat(e.code()).isEqualTo("pdf.extraction.PASSWORD_REQUIRED");
                });
    }

    @Test
    void reportsUnreadableForFilesThatAreNotPdfs() throws IOException {
        Path notPdf = tempDir.resolve("not-a-pdf.pdf");
        Files.writeString(notPdf, "this is not a pdf");

        assertThatThrownBy(() -> extractor.extract(notPdf, PdfPasswordProvider.none()))
                .isInstanceOfSatisfying(PdfExtractionException.class,
                        e -> assertThat(e.reason()).isEqualTo(Reason.UNREADABLE_PDF));
    }

    @Test
    void sha256IsStableAndMatchesTheFileContent() throws IOException {
        Path pdf = createStatementPdf(false);

        String first = extractor.extract(pdf, PdfPasswordProvider.none()).sha256();
        String second = extractor.extract(pdf, PdfPasswordProvider.none()).sha256();

        assertThat(first).isEqualTo(second).hasSize(64).matches("[0-9a-f]{64}");
    }

    private Path createStatementPdf(boolean protect) throws IOException {
        Path file = tempDir.resolve(protect ? "protected.pdf" : "plain.pdf");
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setFont(font, 10);
                write(content, 40, 720, "DATE");
                write(content, 90, 720, "DESCRIPTION");
                write(content, 400, 720, "AMOUNT");
                write(content, 480, 720, "BALANCE");
                write(content, 40, 700, "3/10");
                write(content, 90, 700, "SAMPLE DEPOSIT");
                write(content, 400, 700, "1,234.56");
                write(content, 480, 700, "9,876.54");
            }
            if (protect) {
                StandardProtectionPolicy policy =
                        new StandardProtectionPolicy("owner-" + TEST_PASSWORD, TEST_PASSWORD, new AccessPermission());
                policy.setEncryptionKeyLength(256);
                document.protect(policy);
            }
            document.save(file.toFile());
        }
        return file;
    }

    private static void write(PDPageContentStream content, float x, float y, String text) throws IOException {
        content.beginText();
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
    }
}
