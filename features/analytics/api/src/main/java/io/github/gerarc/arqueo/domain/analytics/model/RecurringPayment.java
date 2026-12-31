package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A movement that comes back: the same description (ignoring digits), direction, category and currency.
 *
 * @param description  the description of the latest occurrence
 * @param occurrences  how many times it happened in the range (at least 2)
 * @param first        date of the first occurrence
 * @param last         date of the latest occurrence
 * @param average      average signed amount (negative: money out)
 * @param cadenceDays  average days between occurrences, rounded; 0 when all happened on the same day
 * @param categoryId   the category of its movements, when they have one
 */
public record RecurringPayment(String description, int occurrences, LocalDate first, LocalDate last, Money average,
        int cadenceDays, Optional<UUID> categoryId) {

    public RecurringPayment {
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(last, "last");
        Objects.requireNonNull(average, "average");
        Objects.requireNonNull(categoryId, "categoryId");
    }
}
