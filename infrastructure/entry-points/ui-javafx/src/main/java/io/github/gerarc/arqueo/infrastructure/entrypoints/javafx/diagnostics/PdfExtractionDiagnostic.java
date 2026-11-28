package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter.ChainedPdfPasswordProvider;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter.ConsolePasswordPrompter;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Development diagnostic (phase 1): opens a PDF and prints its lines with the coordinates of each
 * word, to check that columns can be rebuilt by position.
 *
 * <pre>
 * gradlew :infrastructure:entry-points:ui-javafx:extractionDiagnostic --args="file.pdf [--page N] [--summary]
 *         [--no-mask] [--ytol N] [--out FILE]"
 * </pre>
 *
 * The password is read from the {@code FINANCIAL_PDF_PASSWORD} environment variable (or asked on a
 * terminal). It is never printed or stored.
 */
public final class PdfExtractionDiagnostic {

    private static final double DEFAULT_Y_TOLERANCE = 2.0;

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
            document = extractor.extract(options.file(), passwords);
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

    record Options(Path file, Integer page, boolean summary, boolean mask, double yTolerance, Path out) {

        static Options parse(String[] args) {
            Path file = null;
            Integer page = null;
            boolean summary = false;
            boolean mask = true;
            double yTolerance = DEFAULT_Y_TOLERANCE;
            Path out = null;
            for (int i = 0; i < args.length; i++) {
                switch (args[i].toLowerCase(Locale.ROOT)) {
                    case "--page" -> page = Integer.parseInt(valueAfter(args, i++));
                    case "--summary" -> summary = true;
                    case "--no-mask" -> mask = false;
                    case "--ytol" -> yTolerance = Double.parseDouble(valueAfter(args, i++));
                    case "--out" -> out = Path.of(valueAfter(args, i++));
                    default -> {
                        if (args[i].startsWith("--") || file != null) {
                            throw new IllegalArgumentException("Unexpected argument: " + args[i]);
                        }
                        file = Path.of(args[i]);
                    }
                }
            }
            if (file == null) {
                throw new IllegalArgumentException("Missing PDF file argument");
            }
            return new Options(file, page, summary, mask, yTolerance, out);
        }

        private static String valueAfter(String[] args, int index) {
            if (index + 1 >= args.length) {
                throw new IllegalArgumentException("Missing value after " + args[index]);
            }
            return args[index + 1];
        }
    }
}
