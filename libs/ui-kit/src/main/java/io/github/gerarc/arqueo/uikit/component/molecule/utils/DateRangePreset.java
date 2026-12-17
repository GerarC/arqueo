package io.github.gerarc.arqueo.uikit.component.molecule.utils;

import io.github.gerarc.arqueo.uikit.util.text.KitText;

import java.time.LocalDate;
import java.util.function.Function;

/** The quick ranges offered by the date range picker; each knows its first and last day for a given "today". */
public enum DateRangePreset {

    THIS_MONTH(KitText.THIS_MONTH, today -> new LocalDate[] {today.withDayOfMonth(1), today.withDayOfMonth(today.lengthOfMonth())}),
    LAST_MONTH(KitText.LAST_MONTH, today -> {
        LocalDate lastMonth = today.withDayOfMonth(1).minusMonths(1);
        return new LocalDate[] {lastMonth, lastMonth.withDayOfMonth(lastMonth.lengthOfMonth())};
    }),
    THIS_YEAR(KitText.THIS_YEAR, today -> new LocalDate[] {today.withDayOfYear(1), today.withDayOfYear(today.lengthOfYear())}),
    LAST_30_DAYS(KitText.LAST_30_DAYS, today -> new LocalDate[] {today.minusDays(29), today}),
    LAST_YEAR(KitText.LAST_YEAR, today -> {
        LocalDate lastYear = today.minusYears(1);
        return new LocalDate[] {lastYear.withDayOfYear(1), lastYear.withDayOfYear(lastYear.lengthOfYear())};
    });

    private final KitText label;
    private final Function<LocalDate, LocalDate[]> range;

    DateRangePreset(KitText label, Function<LocalDate, LocalDate[]> range) {
        this.label = label;
        this.range = range;
    }

    public KitText label() {
        return label;
    }

    /** The first and last day of the range for the given "today". */
    public LocalDate[] range(LocalDate today) {
        return range.apply(today);
    }
}
