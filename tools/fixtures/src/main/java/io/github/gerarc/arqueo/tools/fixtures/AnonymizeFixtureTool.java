package io.github.gerarc.arqueo.tools.fixtures;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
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
import java.util.Map;
import java.util.TreeMap;

/**
 * Local development tool: turns a real PDF into an anonymized extraction fixture (JSON).
 *
 * <p>The result keeps real amounts, so it must stay in the git-ignored {@code local-examples} folder; the
 * tool refuses to write anywhere else unless {@code --allow-outside} is given. The report printed on the
 * console lists what was replaced (originals included, unless {@code --hide-originals}); it is never
 * written to a file.
 */
public final class AnonymizeFixtureTool {

    private static final Path LOCAL_FOLDER = Path.of("local-examples");
    private static final Path DEFAULT_TERMS = LOCAL_FOLDER.resolve("anonymize-terms.txt");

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
            extracted = extractor.extract(options.pdf(), passwords);
        } catch (PdfExtractionException e) {
            err.println("Extraction failed: " + e.getMessage());
            System.exit(2);
            return;
        }

        FixtureAnonymizer.Result result = new FixtureAnonymizer(terms).anonymize(extracted);
        Files.createDirectories(target.toAbsolutePath().getParent());
        FixtureJson.write(result.document(), target);

        out.println("Wrote " + target + " (" + result.document().pages().size() + " pages)");
        out.println("Terms loaded: " + terms.size()
                + (terms.isEmpty() ? " (create " + DEFAULT_TERMS + " with one name, street or employer per line)" : ""));
        report(out, result.replacements(), options.hideOriginals());
    }

    private static void report(PrintStream out, List<FixtureAnonymizer.Replacement> replacements, boolean hide) {
        Map<String, Integer> perRule = new TreeMap<>();
        replacements.forEach(r -> perRule.merge(r.rule(), 1, Integer::sum));
        out.println("Replacements by rule: " + (perRule.isEmpty() ? "none" : perRule));
        for (FixtureAnonymizer.Replacement r : replacements) {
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

    record Options(Path pdf, Path terms, Path out, boolean hideOriginals, boolean allowOutside) {

        static Options parse(String[] args) {
            Path pdf = null;
            Path terms = DEFAULT_TERMS;
            Path out = null;
            boolean hide = false;
            boolean allowOutside = false;
            for (int i = 0; i < args.length; i++) {
                switch (args[i].toLowerCase(Locale.ROOT)) {
                    case "--terms" -> terms = Path.of(valueAfter(args, i++));
                    case "--out" -> out = Path.of(valueAfter(args, i++));
                    case "--hide-originals" -> hide = true;
                    case "--allow-outside" -> allowOutside = true;
                    default -> {
                        if (args[i].startsWith("--") || pdf != null) {
                            throw new IllegalArgumentException("Unexpected argument: " + args[i]);
                        }
                        pdf = Path.of(args[i]);
                    }
                }
            }
            if (pdf == null) {
                throw new IllegalArgumentException("Missing PDF file argument");
            }
            return new Options(pdf, terms, out, hide, allowOutside);
        }

        private static String valueAfter(String[] args, int index) {
            if (index + 1 >= args.length) {
                throw new IllegalArgumentException("Missing value after " + args[index]);
            }
            return args[index + 1];
        }
    }
}
