package io.github.gerarc.arqueo.domain.shared.utils;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Map;

/** Gives a year to dates written without one, using the period they belong to (which may span two years). */
public final class PartialDateResolver {

    private PartialDateResolver() {
    }

    /**
     * @param from first day of the period (inclusive)
     * @param to   last day of the period (inclusive)
     * @throws DomainException with code {@code parse.dateOutsidePeriod} if the day and month fall nowhere
     *                         in the period, or {@code parse.dateAmbiguous} if they fall in several years
     */
    public static LocalDate resolve(int day, int month, LocalDate from, LocalDate to) {
        LocalDate found = null;
        for (int year = from.getYear(); year <= to.getYear(); year++) {
            LocalDate candidate;
            try {
                candidate = LocalDate.of(year, month, day);
            } catch (DateTimeException _) {
                continue; // e.g. 29/02 in a non-leap year
            }
            if (!candidate.isBefore(from) && !candidate.isAfter(to)) {
                if (found != null) {
                    throw new DomainException("parse.dateAmbiguous",
                            Map.of("day", String.valueOf(day), "month", String.valueOf(month)));
                }
                found = candidate;
            }
        }
        if (found == null) {
            throw new DomainException("parse.dateOutsidePeriod",
                    Map.of("day", String.valueOf(day), "month", String.valueOf(month)));
        }
        return found;
    }
}
