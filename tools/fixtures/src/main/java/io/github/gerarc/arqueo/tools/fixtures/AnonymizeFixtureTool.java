package io.github.gerarc.arqueo.tools.fixtures;

import io.github.gerarc.arqueo.application.extraction.usecase.OpenProtectedDocumentUseCase;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter.ChainedPdfPasswordProvider;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.helpers.ConsolePasswordPrompter;
import io.github.gerarc.arqueo.tools.fixtures.model.Options;
import io.github.gerarc.arqueo.tools.fixtures.model.Replacement;
import io.github.gerarc.arqueo.tools.fixtures.model.Result;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static io.github.gerarc.arqueo.tools.fixtures.utils.constants.AnonymizeFixtureToolConstants.DEFAULT_TERMS;
import static io.github.gerarc.arqueo.tools.fixtures.utils.constants.AnonymizeFixtureToolConstants.LOCAL_FOLDER;

/**
 * Local development tool: turns a real PDF into an anonymized extraction fixture (JSON).
 *
 * <p>The result keeps real amounts, so it must stay in the git-ignored {@code local-examples} folder; the
 * tool refuses to write anywhere else unless {@code --allow-outside} is given. The report printed on the
 * console lists what was replaced (originals included, unless {@code --hide-originals}); it is never
 * written to a file.
 */
public final class AnonymizeFixtureTool {

    private AnonymizeFixtureTool() {
    }

    public static void main(String[] args) throws IOException {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            err.println("Usage: <file.pdf> [--terms FILE] [--out FILE] [--hide-originals] [--allow-outside]");
            System.exit(1);
            return;
        }

        Path target = options.out() != null ? options.out() : defaultOutput(options.pdf());
        if (!options.allowOutside() && !isInsideLocalFolder(target)) {
            err.println("Refusing to write " + target + " outside " + LOCAL_FOLDER
                    + " (it holds real amounts). Use --allow-outside if you are sure.");
            System.exit(1);
            return;
        }

        List<String> terms = readTerms(options.terms());
        PdfTextExtractor extractor = new PdfBoxTextExtractor();
        PdfPasswordProvider passwords = ChainedPdfPasswordProvider.fromEnvironment(new ConsolePasswordPrompter());
        ExtractedDocument extracted;
        try {
            extracted = new OpenProtectedDocumentUseCase(extractor, passwords).openProtectedDocument(options.pdf());
        } catch (PdfExtractionException e) {
            err.println("Extraction failed: " + e.getMessage());
            System.exit(2);
            return;
        }

        Result result = new FixtureAnonymizer(terms).anonymize(extracted);
        Files.createDirectories(target.toAbsolutePath().getParent());
        FixtureJson.write(result.document(), target);

        out.println("Wrote " + target + " (" + result.document().pages().size() + " pages)");
        out.println("Terms loaded: " + terms.size()
                + (terms.isEmpty() ? " (create " + DEFAULT_TERMS + " with one name, street or employer per line)" : ""));
        report(out, result.replacements(), options.hideOriginals());
    }

    private static void report(PrintStream out, List<Replacement> replacements, boolean hide) {
        Map<String, Integer> perRule = new TreeMap<>();
        replacements.forEach(r -> perRule.merge(r.rule(), 1, Integer::sum));
        out.println("Replacements by rule: " + (perRule.isEmpty() ? "none" : perRule));
        for (Replacement r : replacements) {
            String original = hide ? "*".repeat(r.original().length()) : r.original();
            out.println("  [" + r.rule() + "] " + original + " -> " + r.replacement());
        }
    }

    private static List<String> readTerms(Path file) throws IOException {
        if (file == null || !Files.exists(file)) {
            return List.of();
        }
        List<String> terms = new ArrayList<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String term = line.strip();
            if (!term.isEmpty() && !term.startsWith("#")) {
                terms.add(term);
            }
        }
        return terms;
    }

    private static Path defaultOutput(Path pdf) {
        String name = pdf.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        return LOCAL_FOLDER.resolve("fixtures").resolve(base + ".json");
    }

    private static boolean isInsideLocalFolder(Path target) {
        return target.toAbsolutePath().normalize().startsWith(LOCAL_FOLDER.toAbsolutePath().normalize());
    }
}
