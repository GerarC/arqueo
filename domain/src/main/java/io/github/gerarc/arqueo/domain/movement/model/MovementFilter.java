package io.github.gerarc.arqueo.domain.movement.model;

import java.util.Objects;
import java.util.Optional;

/**
 * Narrows a movement query.
 *
 * @param text      words that must appear in the description, ignoring case, accents and punctuation;
 *                  empty keeps every movement
 * @param direction which sign of amount to keep
 */
public record MovementFilter(Optional<String> text, MovementDirection direction) {

    public MovementFilter {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(direction, "direction");
    }

    /** Keeps every movement. */
    public static MovementFilter none() {
        return new MovementFilter(Optional.empty(), MovementDirection.ALL);
    }
}
