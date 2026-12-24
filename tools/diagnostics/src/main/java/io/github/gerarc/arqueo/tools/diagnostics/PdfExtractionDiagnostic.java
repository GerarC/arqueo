package io.github.gerarc.arqueo.tools.diagnostics;

import io.github.gerarc.arqueo.application.extraction.usecase.OpenProtectedDocumentUseCase;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter.ChainedPdfPasswordProvider;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.helpers.ConsolePasswordPrompter;
import io.github.gerarc.arqueo.tools.diagnostics.model.Options;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Development diagnostic (phase 1): opens a PDF and prints its lines with the coordinates of each
 * word, to check that columns can be rebuilt by position.
 *
 * <pre>
 * gradlew :tools:diagnostics:extractionDiagnostic --args="file.pdf [--page N] [--summary]
 *         [--no-mask] [--ytol N] [--out FILE]"
 * </pre>
 *
 * The password is read from the {@code FINANCIAL_PDF_PASSWORD} environment variable (or asked on a
 * terminal). It is never printed or stored.
 */
public final class PdfExtractionDiagnostic {

    private PdfExtractionDiagnostic() {
    }

    public static void main(String[] args) throws IOException {
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            err.println("Usage: <file.pdf> [--page N] [--summary] [--no-mask] [--ytol N] [--out FILE]");
            System.exit(1);
            return;
        }

        PdfPasswordProvider passwords = ChainedPdfPasswordProvider.fromEnvironment(new ConsolePasswordPrompter());
        PdfTextExtractor extractor = new PdfBoxTextExtractor();
        ExtractedDocument document;
        try {
            document = new OpenProtectedDocumentUseCase(extractor, passwords).openProtectedDocument(options.file());
        } catch (PdfExtractionException e) {
            err.println("Extraction failed: " + e.getMessage());
            System.exit(2);
            return;
        }

        List<String> output = render(document, options);
        if (options.out() != null) {
            Files.write(options.out(), output, StandardCharsets.UTF_8);
            if (!options.mask()) {
                err.println("Warning: unmasked output written to " + options.out()
                        + ". Keep it inside a git-ignored folder and delete it when done.");
            }
            System.out.println("Wrote " + output.size() + " lines to " + options.out());
        } else {
            PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
            output.forEach(out::println);
        }
    }

    static List<String> render(ExtractedDocument document, Options options) {
        if (options.summary()) {
            return DiagnosticFormatter.summary(document, options.yTolerance());
        }
        List<String> lines = new ArrayList<>();
        for (PageContent page : document.pages()) {
            if (options.page() == null || options.page() == page.pageNumber()) {
                lines.addAll(DiagnosticFormatter.formatPage(page, options.yTolerance(), options.mask()));
            }
        }
        if (lines.isEmpty()) {
            lines.add("No such page. The document has " + document.pages().size() + " pages.");
        }
        return lines;
    }
}
