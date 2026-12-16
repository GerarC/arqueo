package io.github.gerarc.arqueo.domain.shared.utils;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.math.BigDecimal;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Strict amount parser for one locale, with no global locale involved: every parser states the locale
 * of its own document.
 *
 * <p>Accepts an optional leading minus sign, grouped or ungrouped integer digits (an empty integer part
 * is allowed, as in {@code .06} or {@code -.02}) and an optional decimal part. Anything else, including
 * misplaced grouping separators and trailing text, is rejected.
 */
public final class AmountParser {

    private AmountParser() {
    }

    public static boolean isAmount(String text, Locale locale) {
        return pattern(locale).matcher(text).matches() && text.chars().anyMatch(Character::isDigit);
    }

    /** @throws DomainException with code {@code parse.invalidAmount} if the text is not an amount */
    public static BigDecimal parse(String text, Locale locale) {
        if (!isAmount(text, locale)) {
            throw new DomainException("parse.invalidAmount", Map.of("text", text, "locale", locale.toLanguageTag()));
        }
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(locale);
        String normalized = text
                .replace(String.valueOf(symbols.getMinusSign()), "-")
                .replace(String.valueOf(symbols.getGroupingSeparator()), "")
                .replace(symbols.getDecimalSeparator(), '.');
        return new BigDecimal(normalized);
    }

    private static Pattern pattern(Locale locale) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(locale);
        String minus = "[-" + Pattern.quote(String.valueOf(symbols.getMinusSign())) + "]?";
        String group = Pattern.quote(String.valueOf(symbols.getGroupingSeparator()));
        String decimal = Pattern.quote(String.valueOf(symbols.getDecimalSeparator()));
        return Pattern.compile(minus + "(?:\\d{1,3}(?:" + group + "\\d{3})+|\\d+)?(?:" + decimal + "\\d+)?");
    }
}
