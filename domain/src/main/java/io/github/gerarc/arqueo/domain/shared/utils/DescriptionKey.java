package io.github.gerarc.arqueo.domain.shared.utils;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Turns the description of a movement into a key that stays the same when only the variable parts change (dates,
 * reference numbers): digits become {@code #}, spaces are collapsed and the text is upper case. Used to find the
 * movements that come back and to compare an amount with the usual amounts of its kind. Pure.
 */
public final class DescriptionKey {

    private static final Pattern DIGITS = Pattern.compile("\\d+");
    private static final Pattern SPACES = Pattern.compile("\\s+");

    private DescriptionKey() {
    }

    public static String of(String description) {
        return SPACES.matcher(DIGITS.matcher(description).replaceAll("#")).replaceAll(" ").trim()
                .toUpperCase(Locale.ROOT);
    }
}
