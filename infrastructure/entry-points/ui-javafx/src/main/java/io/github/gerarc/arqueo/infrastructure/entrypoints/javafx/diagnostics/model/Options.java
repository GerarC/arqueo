package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.model;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.PdfExtractionDiagnosticConstants.DEFAULT_Y_TOLERANCE;

import java.nio.file.Path;
import java.util.Locale;

public record Options(Path file, Integer page, boolean summary, boolean mask, double yTolerance, Path out) {

    public static Options parse(String[] args) {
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
