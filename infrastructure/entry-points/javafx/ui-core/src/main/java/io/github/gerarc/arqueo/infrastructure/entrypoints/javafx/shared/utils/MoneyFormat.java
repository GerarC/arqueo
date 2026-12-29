package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.MoneyParts;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Currency;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.constants.MoneyFormatConstants.MILLION;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.constants.MoneyFormatConstants.WITHOUT_CENTS;

/**
 * Formats amounts of a given currency the way the views show them: rounded to the decimals of that currency and
 * written with the display formats of the chosen language. One instance serves every view, so they all agree.
 */
public final class MoneyFormat {

    private final DisplayFormats formats;

    public MoneyFormat(DisplayFormats formats) {
        this.formats = formats;
    }

    public String format(BigDecimal value, Currency currency) {
        int digits = Math.max(currency.getDefaultFractionDigits(), 0);
        return formats.money(new Money(value.setScale(digits, RoundingMode.HALF_UP), currency));
    }

    public String format(double value, Currency currency) {
        return format(BigDecimal.valueOf(value), currency);
    }

    /** A shorter text for headlines: millions with one decimal; smaller amounts without cents. */
    public String compact(BigDecimal value, Currency currency) {
        if (value.abs().compareTo(MILLION) < 0) {
            return value.abs().compareTo(WITHOUT_CENTS) < 0 ? format(value, currency)
                    : parts(value, currency).whole();
        }
        String text = format(value, currency);
        int digit = 0;
        while (digit < text.length() && !Character.isDigit(text.charAt(digit))) {
            digit++;
        }
        NumberFormat number = NumberFormat.getNumberInstance(formats.formatLocale());
        number.setMaximumFractionDigits(1);
        return text.substring(0, digit) + number.format(value.abs().divide(MILLION, 1, RoundingMode.HALF_UP)) + " M";
    }

    /** The headline form of a figure; {@link MoneyParts#fraction()} is empty when it is abbreviated. */
    public MoneyParts headline(BigDecimal value, Currency currency) {
        return value.abs().compareTo(MILLION) < 0 ? parts(value, currency)
                : new MoneyParts(compact(value, currency), "");
    }

    /** The same text split at the decimal separator (the whole text when the currency has no decimals). */
    public MoneyParts parts(BigDecimal value, Currency currency) {
        String text = format(value, currency);
        int digits = Math.max(currency.getDefaultFractionDigits(), 0);
        char separator = DecimalFormatSymbols.getInstance(formats.formatLocale()).getDecimalSeparator();
        int at = text.lastIndexOf(separator);
        boolean splittable = digits > 0 && at >= 0 && text.length() - at - 1 == digits;
        return splittable ? new MoneyParts(text.substring(0, at), text.substring(at)) : new MoneyParts(text, "");
    }
}
