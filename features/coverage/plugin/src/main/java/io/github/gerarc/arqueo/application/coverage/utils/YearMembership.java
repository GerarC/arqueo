package io.github.gerarc.arqueo.application.coverage.utils;

import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Decides which calendar years a statement or a run of days belongs to. Pure.
 *
 * <p>A statement belongs to every year from the year of its first day to the year of its last day, so a
 * statement from December to January shows up in both years. Movements are different: each belongs to
 * the year of its own date.
 */
public final class YearMembership {

    private YearMembership() {
    }

    /** Every year the period touches, ascending. */
    public static List<Integer> yearsOf(StatementPeriod period) {
        return IntStream.rangeClosed(period.from().getYear(), period.to().getYear()).boxed().toList();
    }

    public static boolean touches(StatementPeriod period, int year) {
        return year == ALL_YEARS || period.from().getYear() <= year && year <= period.to().getYear();
    }

    /** January 1 to December 31 of the year. */
    public static DateRange yearRange(int year) {
        if (year == ALL_YEARS) {
            return new DateRange(LocalDate.MIN, LocalDate.MAX);
        }
        return new DateRange(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
    }

    /** The part of the range inside the year, or empty when they do not meet. */
    public static Optional<DateRange> clip(DateRange range, int year) {
        DateRange whole = yearRange(year);
        LocalDate from = range.from().isBefore(whole.from()) ? whole.from() : range.from();
        LocalDate to = range.to().isAfter(whole.to()) ? whole.to() : range.to();
        return to.isBefore(from) ? Optional.empty() : Optional.of(new DateRange(from, to));
    }

    /** Whether one of the periods contains December 31 of the year. */
    public static boolean coversYearEnd(List<StatementPeriod> periods, int year) {
        if (year == ALL_YEARS) {
            return true;
        }
        LocalDate yearEnd = LocalDate.of(year, 12, 31);
        return periods.stream().anyMatch(period -> period.contains(yearEnd));
    }
}
