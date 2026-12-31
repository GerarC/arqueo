package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import java.time.LocalDate;
import java.util.Optional;

/**
 * A change in a recurring charge.
 *
 * @param kind        what happened
 * @param description the description of the latest occurrence
 * @param previous    what it used to cost, for a price increase
 * @param amount      what it costs: the latest charge (positive)
 * @param date        the latest charge; for a new one, the first
 */
public record RecurringChange(RecurringChangeKind kind, String description, Optional<Money> previous, Money amount,
        LocalDate date) {
}
