package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.utils.constants.DisplayFormatsConstants.COLOMBIA;

/**
 * How dates and money are shown, independent of the language of the texts.
 *
 * <p>The format locale is the operating system one when it speaks the UI language; otherwise a fixed one
 * for that language (es-CO for Spanish, en-US for English), so Colombian pesos read the way the user expects.
 */
public final class DisplayFormats {

    private final Locale formatLocale;
    private final DateTimeFormatter dateFormatter;

    public DisplayFormats(Locale formatLocale) {
        this.formatLocale = formatLocale;
        this.dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(formatLocale);
    }

    /** Picks the format locale for a UI language given the operating system locale. */
    public static DisplayFormats forLanguage(SupportedLanguage language, Locale systemLocale) {
        if (systemLocale.getLanguage().equals(language.locale().getLanguage())) {
            return new DisplayFormats(systemLocale);
        }
        return new DisplayFormats(switch (language) {
            case SPANISH -> COLOMBIA;
            case ENGLISH -> Locale.US;
        });
    }

    public Locale formatLocale() {
        return formatLocale;
    }

    /** The amount without its currency, for a table that says the currency once. */
    public String amount(Money money) {
        NumberFormat format = NumberFormat.getNumberInstance(formatLocale);
        int digits = Math.max(money.currency().getDefaultFractionDigits(), 0);
        format.setMinimumFractionDigits(digits);
        format.setMaximumFractionDigits(digits);
        return format.format(money.amount());
    }

    /** The amount with the currency of the data and that currency's own number of decimals. */
    public String money(Money money) {
        NumberFormat format = NumberFormat.getCurrencyInstance(formatLocale);
        format.setCurrency(money.currency());
        int digits = Math.max(money.currency().getDefaultFractionDigits(), 0);
        format.setMinimumFractionDigits(digits);
        format.setMaximumFractionDigits(digits);
        // Some locales print a bare currency code glued to the digits ("COP1,234.00"): keep a space after it.
        return format.format(money.amount()).replaceAll("([A-Z]{3})(?=[0-9])", "$1 ");
    }

    public String date(LocalDate date) {
        return dateFormatter.format(date);
    }

    /** The date with the name of the day of the week in front ("Monday, Jan 6, 2025"). */
    public String dateWithWeekday(LocalDate date) {
        return date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, formatLocale) + ", "
                + dateFormatter.format(date);
    }
}
