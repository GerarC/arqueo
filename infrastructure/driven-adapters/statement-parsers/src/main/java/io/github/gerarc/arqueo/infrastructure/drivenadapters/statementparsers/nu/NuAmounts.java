package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu;

import io.github.gerarc.arqueo.domain.shared.utils.AmountParser;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Amounts as the Nu Colombia statement prints them: an optional {@code +} or {@code -}, the {@code $} symbol and
 * a Colombian-style number ({@code -$1.234,56}). The plus/minus and dollar forms belong to this document, so they
 * are handled here and the shared {@link AmountParser} stays strict.
 */
final class NuAmounts {

    /** How an amount is signed in the document. */
    enum Sign {
        PLUS, MINUS, NONE
    }

    /**
     * @param magnitude the number without sign, never negative
     * @param sign      the sign printed in front of the {@code $}
     */
    record Parsed(BigDecimal magnitude, Sign sign) {

        boolean isZero() {
            return magnitude.signum() == 0;
        }

        /** The amount with its sign applied; an unsigned amount is positive. */
        BigDecimal signed() {
            return sign == Sign.MINUS ? magnitude.negate() : magnitude;
        }
    }

    private static final Locale LOCALE = Locale.of("es", "CO");
    private static final Pattern FORMAT = Pattern.compile("([+-])?\\$(.+)");

    private NuAmounts() {
    }

    /** True if the text has the shape of a Nu amount, including its number. */
    static boolean matches(String text) {
        Matcher matcher = FORMAT.matcher(text);
        return matcher.matches() && isNumber(matcher.group(2));
    }

    /** @throws IllegalArgumentException if the text is not a Nu amount */
    static Parsed parse(String text) {
        Matcher matcher = FORMAT.matcher(text);
        if (!matcher.matches() || !isNumber(matcher.group(2))) {
            throw new IllegalArgumentException("Not a Nu amount: " + text);
        }
        Sign sign = switch (matcher.group(1) == null ? "" : matcher.group(1)) {
            case "+" -> Sign.PLUS;
            case "-" -> Sign.MINUS;
            default -> Sign.NONE;
        };
        return new Parsed(AmountParser.parse(matcher.group(2), LOCALE), sign);
    }

    /** The number after the {@code $} must be unsigned (a sign there would be a second sign). */
    private static boolean isNumber(String number) {
        return !number.startsWith("-") && AmountParser.isAmount(number, LOCALE);
    }
}
