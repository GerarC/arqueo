package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils;

import java.time.LocalDate;

import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;

/** The first and last day a year of the tree stands for; "all years" has no real ends. */
public final class YearPeriod {

    private YearPeriod() {
    }

    public static LocalDate first(int year) {
        return year == ALL_YEARS ? LocalDate.of(1900, 1, 1) : LocalDate.of(year, 1, 1);
    }

    public static LocalDate last(int year) {
        return year == ALL_YEARS ? LocalDate.of(2999, 12, 31) : LocalDate.of(year, 12, 31);
    }
}
