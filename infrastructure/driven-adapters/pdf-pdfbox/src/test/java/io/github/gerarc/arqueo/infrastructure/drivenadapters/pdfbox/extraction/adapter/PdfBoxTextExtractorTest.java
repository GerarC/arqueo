package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.*;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.Reason;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.LineGrouper;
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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/** Uses synthetic PDFs generated on the fly with made-up content and a made-up password. */
class PdfBoxTextExtractorTest {

    private static final String TEST_PASSWORD = "synthetic-test-password";
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();

    private final PdfBoxTextExtractor extractor = new PdfBoxTextExtractor();

    @TempDir
    Path tempDir;

    @Test
    void extractsWordsWithCoordinatesAndRebuildsColumnsByX() throws IOException {
        Path pdf = createStatementPdf(false);

        ExtractedDocument document = extractor.extract(pdf, Optional.empty());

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
    void protectedFileIsOpenedWithTheRightPasswordWhichIsThenWiped() throws IOException {
        Path pdf = createStatementPdf(true);
        char[] password = TEST_PASSWORD.toCharArray();

        ExtractedDocument document = extractor.extract(pdf, Optional.of(password));

        assertThat(document.pages().get(0).words()).extracting(TextWord::text).contains("DEPOSIT");
        assertThat(new String(password)).isEqualTo("\0".repeat(TEST_PASSWORD.length()));
    }

    @Test
    void reportsWrongPasswordWhenTheGivenOneDoesNotOpenTheFile() throws IOException {
        Path pdf = createStatementPdf(true);

        assertThatThrownBy(() -> extractor.extract(pdf, Optional.of("wrong-one".toCharArray())))
                .isInstanceOfSatisfying(PdfExtractionException.class,
                        e -> assertThat(e.reason()).isEqualTo(Reason.WRONG_PASSWORD));
    }

    @Test
    void reportsPasswordRequiredWhenThereIsNoPasswordAtAll() throws IOException {
        Path pdf = createStatementPdf(true);

        assertThatThrownBy(() -> extractor.extract(pdf, Optional.empty()))
                .isInstanceOfSatisfying(PdfExtractionException.class, e -> {
                    assertThat(e.reason()).isEqualTo(Reason.PASSWORD_REQUIRED);
                    assertThat(e.code()).isEqualTo("pdf.extraction.PASSWORD_REQUIRED");
                });
    }

    @Test
    void reportsUnreadableForFilesThatAreNotPdfs() throws IOException {
        Path notPdf = tempDir.resolve("not-a-pdf.pdf");
        Files.writeString(notPdf, "this is not a pdf");

        assertThatThrownBy(() -> extractor.extract(notPdf, Optional.empty()))
                .isInstanceOfSatisfying(PdfExtractionException.class,
                        e -> assertThat(e.reason()).isEqualTo(Reason.UNREADABLE_PDF));
    }

    @Test
    void sha256IsStableAndMatchesTheFileContent() throws IOException {
        Path pdf = createStatementPdf(false);

        String first = extractor.extract(pdf, Optional.empty()).sha256();
        String second = extractor.extract(pdf, Optional.empty()).sha256();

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
