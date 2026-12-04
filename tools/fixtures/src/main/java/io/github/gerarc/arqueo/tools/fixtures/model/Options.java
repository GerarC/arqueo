package io.github.gerarc.arqueo.tools.fixtures.model;

import java.nio.file.Path;
import java.util.Locale;

import static io.github.gerarc.arqueo.tools.fixtures.utils.constants.AnonymizeFixtureToolConstants.DEFAULT_TERMS;

public record Options(Path pdf, Path terms, Path out, boolean hideOriginals, boolean allowOutside) {

    public static Options parse(String[] args) {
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
