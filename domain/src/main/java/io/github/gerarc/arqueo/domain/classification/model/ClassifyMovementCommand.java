package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Request to classify one movement by hand. When both the type and the category are empty the manual classification
 * is removed and the rules decide again.
 */
public record ClassifyMovementCommand(UUID movementId, Optional<TransactionType> type, Optional<UUID> categoryId) {

    public ClassifyMovementCommand {
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(categoryId, "categoryId");
    }

    /** Whether the request removes the manual classification. */
    public boolean clears() {
        return type.isEmpty() && categoryId.isEmpty();
    }
}
