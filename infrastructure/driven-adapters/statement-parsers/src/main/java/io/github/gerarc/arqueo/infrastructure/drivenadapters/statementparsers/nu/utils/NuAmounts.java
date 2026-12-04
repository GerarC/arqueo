package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.shared.utils.AmountParser;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Sign;

import java.util.regex.Matcher;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAmountsConstants.FORMAT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAmountsConstants.LOCALE;

/**
 * Amounts as the Nu Colombia statement prints them: an optional {@code +} or {@code -}, the {@code $} symbol and
 * a Colombian-style number ({@code -$1.234,56}). The plus/minus and dollar forms belong to this document, so they
 * are handled here and the shared {@link AmountParser} stays strict.
 */
public final class NuAmounts {

    private NuAmounts() {
    }

    /** True if the text has the shape of a Nu amount, including its number. */
    public static boolean matches(String text) {
        Matcher matcher = FORMAT.matcher(text);
        return matcher.matches() && isNumber(matcher.group(2));
    }

    /** @throws IllegalArgumentException if the text is not a Nu amount */
    public static Parsed parse(String text) {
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

    /** Like {@link #parse(String)}, but reports a bad amount as a parse error of the given line. */
    public static Parsed parse(String text, NumberedLine line) {
        try {
            return parse(text);
        } catch (IllegalArgumentException _) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    /** The number after the {@code $} must be unsigned (a sign there would be a second sign). */
    private static boolean isNumber(String number) {
        return !number.startsWith("-") && AmountParser.isAmount(number, LOCALE);
    }
}
