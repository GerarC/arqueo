package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Objects;

/** What was spent under one description in the two periods of a comparison. */
public record SpendingDriver(String description, Money current, int currentCount, Money previous, int previousCount) {

    public SpendingDriver {
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(previous, "previous");
    }

    public Money difference() {
        return current.minus(previous);
    }
}
