package io.github.gerarc.arqueo.domain.movement.model;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Narrows a movement query.
 *
 * @param text            words that must appear in the description, ignoring case, accents and punctuation;
 *                        empty keeps every movement
 * @param direction       which sign of amount to keep
 * @param types           the types to keep; empty keeps every type
 * @param minAmount       smallest absolute amount to keep, when set
 * @param maxAmount       largest absolute amount to keep, when set
 * @param excludeInternal drops the movements that are one side of an internal transfer
 * @param anomaliesOnly   keeps only the movements whose amount is unusually large for their kind
 * @param category        keeps only the movements of one category, or without any; empty keeps every movement
 */
public record MovementFilter(Optional<String> text, MovementDirection direction, Set<TransactionType> types,
        Optional<BigDecimal> minAmount, Optional<BigDecimal> maxAmount, boolean excludeInternal,
        boolean anomaliesOnly, Optional<CategorySelection> category) {

    public MovementFilter {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(direction, "direction");
        Objects.requireNonNull(minAmount, "minAmount");
        Objects.requireNonNull(maxAmount, "maxAmount");
        Objects.requireNonNull(category, "category");
        types = Set.copyOf(types);
    }

    /** A filter that keeps every category. */
    public MovementFilter(Optional<String> text, MovementDirection direction, Set<TransactionType> types,
            Optional<BigDecimal> minAmount, Optional<BigDecimal> maxAmount, boolean excludeInternal,
            boolean anomaliesOnly) {
        this(text, direction, types, minAmount, maxAmount, excludeInternal, anomaliesOnly, Optional.empty());
    }

    /** A filter on the text and the direction only. */
    public MovementFilter(Optional<String> text, MovementDirection direction) {
        this(text, direction, Set.of(), Optional.empty(), Optional.empty(), false, false);
    }

    /** Keeps every movement. */
    public static MovementFilter none() {
        return new MovementFilter(Optional.empty(), MovementDirection.ALL);
    }
}
