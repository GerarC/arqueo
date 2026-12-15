package io.github.gerarc.arqueo.pluginapi.domain.movement.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Which movements to read.
 *
 * @param from first day, inclusive
 * @param to   last day, inclusive
 * @param text only movements whose description contains this text (ignoring case), or empty for all
 */
public record MovementRequest(LocalDate from, LocalDate to, Optional<String> text) {

    public MovementRequest {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(text, "text");
    }

    /** Every movement of the range. */
    public MovementRequest(LocalDate from, LocalDate to) {
        this(from, to, Optional.empty());
    }
}
