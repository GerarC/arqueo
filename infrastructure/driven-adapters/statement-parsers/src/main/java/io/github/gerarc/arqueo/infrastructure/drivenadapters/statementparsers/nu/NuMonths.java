package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu;

import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import java.util.Map;
import java.util.OptionalInt;

/**
 * Spanish month abbreviations as Nu prints them in the movements list ({@code oct}, {@code dic}...).
 * Comparison ignores case, accents and a trailing dot. Anything not listed is rejected so a new spelling is
 * noticed instead of guessed.
 */
final class NuMonths {

    // Month abbreviations printed in the Nu Colombia account statement (and the common "sept" spelling).
    private static final Map<String, Integer> MONTHS = Map.ofEntries(
            Map.entry("ENE", 1), Map.entry("FEB", 2), Map.entry("MAR", 3), Map.entry("ABR", 4),
            Map.entry("MAY", 5), Map.entry("JUN", 6), Map.entry("JUL", 7), Map.entry("AGO", 8),
            Map.entry("SEP", 9), Map.entry("SEPT", 9), Map.entry("OCT", 10), Map.entry("NOV", 11),
            Map.entry("DIC", 12));

    private NuMonths() {
    }

    /** @return the month number 1..12, or empty if the text is not a known abbreviation */
    static OptionalInt parse(String text) {
        Integer month = MONTHS.get(TextNormalizer.key(text));
        return month == null ? OptionalInt.empty() : OptionalInt.of(month);
    }
}
