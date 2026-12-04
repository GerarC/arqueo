package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter;

import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.importing.model.SourceFile;
import io.github.gerarc.arqueo.domain.importing.model.SourceFileKind;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.Sha256;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Works on synthetic files: minimal byte files starting with the PDF marker, plus one PDF made by PDFBox. */
class PdfFileSourceAdapterTest {

    private static final String EMPTY_DIGEST = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
    private static final FileTime OLD_TIME = FileTime.from(Instant.parse("2020-01-02T03:04:05Z"));

    private final PdfFileSourceAdapter adapter = new PdfFileSourceAdapter();

    @TempDir
    Path tempDir;

    @Test
    void walksNestedFoldersAndReturnsEveryPdfSortedByPath() throws IOException {
        Path root = Files.createDirectories(tempDir.resolve("statements"));
        Path nested = Files.createDirectories(root.resolve("2026").resolve("quarter-one"));
        Path inner = Files.createDirectories(root.resolve("archive"));
        Path first = writePdf(root.resolve("z-summary.pdf"), "summary");
        Path second = writePdf(nested.resolve("march.pdf"), "march");
        Path third = writePdf(inner.resolve("old.pdf"), "old");

        List<SourceFile> found = adapter.list(List.of(root));

        List<Path> expected = new ArrayList<>(List.of(first, second, third));
        expected.sort(Comparator.comparing(Path::toString));
        assertThat(found).extracting(SourceFile::path).containsExactlyElementsOf(expected);
        assertThat(found).extracting(SourceFile::kind).containsOnly(SourceFileKind.PDF);
    }

    @Test
    void textFileThatStartsWithThePdfMarkerIsIncludedFromAFolder() throws IOException {
        Path root = Files.createDirectories(tempDir.resolve("mixed"));
        Path disguised = root.resolve("notes.txt");
        Files.writeString(disguised, "%PDF-1.4\nsynthetic body");

        List<SourceFile> found = adapter.list(List.of(root));

        assertThat(found).singleElement().satisfies(file -> {
            assertThat(file.path()).isEqualTo(disguised);
            assertThat(file.kind()).isEqualTo(SourceFileKind.PDF);
        });
    }

    @Test
    void pdfNamedFileWithoutTheMarkerIsSkippedInsideAFolder() throws IOException {
        Path root = Files.createDirectories(tempDir.resolve("mixed-names"));
        Path real = writePdf(root.resolve("real.pdf"), "real");
        Files.writeString(root.resolve("fake.pdf"), "this is plain text named like a PDF");

        List<SourceFile> found = adapter.list(List.of(root));

        assertThat(found).extracting(SourceFile::path).containsExactly(real);
    }

    @Test
    void emptyFileInsideAFolderIsSkipped() throws IOException {
        Path root = Files.createDirectories(tempDir.resolve("with-empty"));
        Files.write(root.resolve("empty.pdf"), new byte[0]);

        assertThat(adapter.list(List.of(root))).isEmpty();
    }

    @Test
    void explicitNonPdfFileIsReturnedAsNotPdfWithItsHash() throws IOException {
        Path notPdf = tempDir.resolve("explicit-notes.pdf");
        Files.writeString(notPdf, "plain text, not a statement");

        List<SourceFile> found = adapter.list(List.of(notPdf));

        assertThat(found).singleElement().satisfies(file -> {
            assertThat(file.kind()).isEqualTo(SourceFileKind.NOT_PDF);
            assertThat(file.sha256()).contains(Sha256.of(notPdf));
        });
    }

    @Test
    void explicitEmptyFileIsReturnedAsNotPdfWithTheDigestOfNothing() throws IOException {
        Path empty = tempDir.resolve("empty-explicit.txt");
        Files.write(empty, new byte[0]);

        List<SourceFile> found = adapter.list(List.of(empty));

        assertThat(found).singleElement().satisfies(file -> {
            assertThat(file.kind()).isEqualTo(SourceFileKind.NOT_PDF);
            assertThat(file.sha256()).contains(EMPTY_DIGEST);
        });
    }

    @Test
    void explicitPdfFileIsReturnedAsPdfWithItsHash() throws IOException {
        Path pdf = writePdf(tempDir.resolve("single.pdf"), "single");

        List<SourceFile> found = adapter.list(List.of(pdf));

        assertThat(found).singleElement().satisfies(file -> {
            assertThat(file.kind()).isEqualTo(SourceFileKind.PDF);
            assertThat(file.path()).isEqualTo(pdf);
            assertThat(file.sha256()).contains(Sha256.of(pdf));
        });
    }

    @Test
    void missingRootIsReturnedAsUnreadableWithoutHash() {
        Path missing = tempDir.resolve("no-such-file.pdf");

        List<SourceFile> found = adapter.list(List.of(missing));

        assertThat(found).singleElement().satisfies(file -> {
            assertThat(file.kind()).isEqualTo(SourceFileKind.UNREADABLE);
            assertThat(file.sha256()).isEmpty();
        });
    }

    @Test
    void resultDoesNotDependOnTheOrderInWhichFilesWereCreated() throws IOException {
        Path forward = Files.createDirectories(tempDir.resolve("forward"));
        Path backward = Files.createDirectories(tempDir.resolve("backward"));
        for (String name : List.of("alpha.pdf", "bravo.pdf", "charlie.pdf")) {
            writePdf(forward.resolve(name), name);
        }
        for (String name : List.of("charlie.pdf", "bravo.pdf", "alpha.pdf")) {
            writePdf(backward.resolve(name), name);
        }

        assertThat(relativeNames(adapter.list(List.of(forward))))
                .containsExactly("alpha.pdf", "bravo.pdf", "charlie.pdf");
        assertThat(relativeNames(adapter.list(List.of(backward))))
                .containsExactly("alpha.pdf", "bravo.pdf", "charlie.pdf");
    }

    @Test
    void rootsKeepTheOrderTheyWereGiven() throws IOException {
        Path first = Files.createDirectories(tempDir.resolve("zeta-root"));
        Path second = Files.createDirectories(tempDir.resolve("alpha-root"));
        Path inFirst = writePdf(first.resolve("a.pdf"), "a");
        Path inSecond = writePdf(second.resolve("b.pdf"), "b");

        assertThat(adapter.list(List.of(first, second)))
                .extracting(SourceFile::path).containsExactly(inFirst, inSecond);
        assertThat(adapter.list(List.of(second, first)))
                .extracting(SourceFile::path).containsExactly(inSecond, inFirst);
    }

    @Test
    void fileReachedFromTwoRootsIsReturnedOnce() throws IOException {
        Path folder = Files.createDirectories(tempDir.resolve("overlap"));
        Path pdf = writePdf(folder.resolve("shared.pdf"), "shared");

        List<SourceFile> found = adapter.list(List.of(folder, pdf));

        assertThat(found).extracting(SourceFile::path).containsExactly(pdf);
    }

    @Test
    void sameFileGivenTwiceWithDifferentSpellingIsReturnedOnce() throws IOException {
        Path folder = Files.createDirectories(tempDir.resolve("spelling"));
        Path pdf = writePdf(folder.resolve("once.pdf"), "once");
        Path spelledDifferently = folder.resolve("..").resolve("spelling").resolve("once.pdf");

        List<SourceFile> found = adapter.list(List.of(pdf, spelledDifferently));

        assertThat(found).hasSize(1);
    }

    @Test
    void everyHashIsTheSha256OfTheFileBytes() throws IOException {
        Path root = Files.createDirectories(tempDir.resolve("hashes"));
        writePdf(root.resolve("one.pdf"), "one");
        writePdf(root.resolve("two.pdf"), "two");

        List<SourceFile> found = adapter.list(List.of(root));

        assertThat(found).hasSize(2);
        for (SourceFile file : found) {
            assertThat(file.sha256()).contains(Sha256.of(file.path()));
        }
    }

    @Test
    void listingLeavesEveryFileUntouched() throws IOException {
        Path root = Files.createDirectories(tempDir.resolve("read-only"));
        Path pdf = writePdf(root.resolve("keep.pdf"), "keep");
        Path disguised = root.resolve("keep.txt");
        Files.writeString(disguised, "%PDF-1.4 disguised");
        Path notes = tempDir.resolve("explicit.txt");
        Files.writeString(notes, "explicit plain text");
        for (Path file : List.of(pdf, disguised, notes)) {
            Files.setLastModifiedTime(file, OLD_TIME);
        }
        byte[] pdfBytes = Files.readAllBytes(pdf);
        byte[] disguisedBytes = Files.readAllBytes(disguised);
        byte[] notesBytes = Files.readAllBytes(notes);

        adapter.list(List.of(root, notes));

        assertThat(Files.readAllBytes(pdf)).isEqualTo(pdfBytes);
        assertThat(Files.readAllBytes(disguised)).isEqualTo(disguisedBytes);
        assertThat(Files.readAllBytes(notes)).isEqualTo(notesBytes);
        assertThat(Files.size(pdf)).isEqualTo(pdfBytes.length);
        assertThat(Files.getLastModifiedTime(pdf)).isEqualTo(OLD_TIME);
        assertThat(Files.getLastModifiedTime(disguised)).isEqualTo(OLD_TIME);
        assertThat(Files.getLastModifiedTime(notes)).isEqualTo(OLD_TIME);
        try (var entries = Files.list(root)) {
            assertThat(entries).hasSize(2);
        }
    }

    @Test
    void symbolicLinksInsideAFolderAreNotFollowed() throws IOException {
        Path outside = Files.createDirectories(tempDir.resolve("outside"));
        Path target = writePdf(outside.resolve("elsewhere.pdf"), "elsewhere");
        Path folder = Files.createDirectories(tempDir.resolve("with-links"));
        Path real = writePdf(folder.resolve("inside.pdf"), "inside");
        createSymlinkOrSkip(folder.resolve("link-to-file.pdf"), target);
        createSymlinkOrSkip(folder.resolve("link-to-folder"), outside);

        List<SourceFile> found = adapter.list(List.of(folder));

        assertThat(found).extracting(SourceFile::path).containsExactly(real);
    }

    @Test
    void pdfWrittenByPdfBoxIsRecognisedAndHashedLikeTheExtractor() throws IOException {
        Path pdf = createPdfWithPdfBox(tempDir.resolve("made-by-pdfbox.pdf"));

        List<SourceFile> found = adapter.list(List.of(pdf));

        assertThat(found).singleElement().satisfies(file -> {
            assertThat(file.kind()).isEqualTo(SourceFileKind.PDF);
            assertThat(file.sha256()).contains(Sha256.of(pdf));
        });
    }

    @Test
    void textExtractorReportsTheSameShaAsTheSourceAdapter() throws IOException {
        Path pdf = createPdfWithPdfBox(tempDir.resolve("same-sha.pdf"));

        String fromExtractor = new PdfBoxTextExtractor().extract(pdf, PdfPasswordProvider.none()).sha256();
        String fromSource = adapter.list(List.of(pdf)).get(0).sha256().orElseThrow();

        assertThat(fromExtractor).isEqualTo(fromSource).isEqualTo(Sha256.of(pdf));
    }

    private static void createSymlinkOrSkip(Path link, Path target) {
        try {
            Files.createSymbolicLink(link, target);
        } catch (IOException | UnsupportedOperationException e) {
            Assumptions.assumeTrue(false, "This OS does not allow creating symbolic links here: " + e.getClass());
        }
    }

    private static Path writePdf(Path file, String body) throws IOException {
        Files.writeString(file, "%PDF-1.4\n% synthetic " + body + "\n", StandardCharsets.US_ASCII);
        return file;
    }

    private static List<String> relativeNames(List<SourceFile> files) {
        return files.stream().map(file -> file.path().getFileName().toString()).toList();
    }

    private static Path createPdfWithPdfBox(Path file) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                content.beginText();
                content.newLineAtOffset(40, 720);
                content.showText("SYNTHETIC LINE");
                content.endText();
            }
            document.save(file.toFile());
        }
        return file;
    }
}
