package io.github.gerarc.arqueo.domain.planning.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * The spending of one category in two periods. A category that only appears in one period has zero in the other.
 * An empty category id means the movements have no category.
 */
public record CategoryChange(Optional<UUID> categoryId, MoneyChange spending, List<SpendingDriver> drivers) {

    public CategoryChange {
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(spending, "spending");
        drivers = List.copyOf(drivers);
    }

    public CategoryChange(Optional<UUID> categoryId, MoneyChange spending) {
        this(categoryId, spending, List.of());
    }
}
