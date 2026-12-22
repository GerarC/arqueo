package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model;

import io.github.gerarc.arqueo.domain.movement.model.CategorySelection;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * The filters that only the movements tables use (the other views ignore them): the types, a range of absolute
 * amounts, dropping the internal transfers and keeping only the anomalies.
 *
 * @param types           the types to keep; empty keeps every type
 * @param minAmount       smallest absolute amount to keep
 * @param maxAmount       largest absolute amount to keep
 * @param excludeInternal drops the movements that are one side of an internal transfer
 * @param anomaliesOnly   keeps only the anomalies
 */
public record MovementExtras(Set<TransactionType> types, Optional<BigDecimal> minAmount,
        Optional<BigDecimal> maxAmount, boolean excludeInternal, boolean anomaliesOnly,
        Optional<CategorySelection> category) {

    public MovementExtras {
        Objects.requireNonNull(minAmount, "minAmount");
        Objects.requireNonNull(maxAmount, "maxAmount");
        Objects.requireNonNull(category, "category");
        types = Set.copyOf(types);
    }

    /** No extra filter. */
    public MovementExtras(Set<TransactionType> types, Optional<BigDecimal> minAmount,
            Optional<BigDecimal> maxAmount, boolean excludeInternal, boolean anomaliesOnly) {
        this(types, minAmount, maxAmount, excludeInternal, anomaliesOnly, Optional.empty());
    }

    public static MovementExtras none() {
        return new MovementExtras(Set.of(), Optional.empty(), Optional.empty(), false, false);
    }

    /** How many of the five filters are set. */
    public int activeCount() {
        return (types.isEmpty() ? 0 : 1) + (minAmount.isPresent() ? 1 : 0) + (maxAmount.isPresent() ? 1 : 0)
                + (excludeInternal ? 1 : 0) + (anomaliesOnly ? 1 : 0) + (category.isPresent() ? 1 : 0);
    }
}
