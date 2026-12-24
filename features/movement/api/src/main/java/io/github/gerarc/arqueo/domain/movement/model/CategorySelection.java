package io.github.gerarc.arqueo.domain.movement.model;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** One category to keep; an empty id stands for the movements that have none. */
public record CategorySelection(Optional<UUID> categoryId) {

    public CategorySelection {
        Objects.requireNonNull(categoryId, "categoryId");
    }
}
