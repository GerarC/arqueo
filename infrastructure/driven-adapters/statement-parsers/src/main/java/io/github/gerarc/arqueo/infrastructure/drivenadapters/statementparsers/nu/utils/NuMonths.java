package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils;

import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;

import java.util.OptionalInt;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuMonthsConstants.FULL_NAMES;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuMonthsConstants.MONTHS;

/**
 * Spanish month abbreviations as Nu prints them in the movements list ({@code oct}, {@code dic}...).
 * Comparison ignores case, accents and a trailing dot. Anything not listed is rejected so a new spelling is
 * noticed instead of guessed.
 */
public final class NuMonths {

    private NuMonths() {
    }

    /** @return the month number 1..12, or empty if the text is not a known full month name */
    public static OptionalInt parseFullName(String text) {
        Integer month = FULL_NAMES.get(TextNormalizer.key(text));
        return month == null ? OptionalInt.empty() : OptionalInt.of(month);
    }

    /** @return the month number 1..12, or empty if the text is not a known abbreviation */
    public static OptionalInt parse(String text) {
        Integer month = MONTHS.get(TextNormalizer.key(text));
        return month == null ? OptionalInt.empty() : OptionalInt.of(month);
    }
}
