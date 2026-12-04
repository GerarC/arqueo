package io.github.gerarc.arqueo.domain.analytics.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One visit of a recurring movement: several movements of the same description on the same day or on consecutive days
 * count as one.
 *
 * @param date  the date of the first movement of the visit
 * @param total the sum of the amounts of the visit
 */
public record RecurringVisit(LocalDate date, BigDecimal total) {
}
