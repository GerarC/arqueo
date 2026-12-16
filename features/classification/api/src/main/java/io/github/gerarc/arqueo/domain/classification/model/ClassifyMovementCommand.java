package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Request to classify one movement, by hand or for a plugin. When both the type and the category are empty the
 * classification of that origin is removed and the rules decide again.
 *
 * @param origin {@code MANUAL} for the user, {@code PLUGIN} for a plugin; a rule classification is not asked for here
 */
public record ClassifyMovementCommand(UUID movementId, Optional<TransactionType> type, Optional<UUID> categoryId,
        ClassificationOrigin origin) {

    public ClassifyMovementCommand {
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(origin, "origin");
        if (origin == ClassificationOrigin.RULE) {
            throw new IllegalArgumentException("a rule classification is not requested through a command");
        }
    }

    /** A request by the user. */
    public ClassifyMovementCommand(UUID movementId, Optional<TransactionType> type, Optional<UUID> categoryId) {
        this(movementId, type, categoryId, ClassificationOrigin.MANUAL);
    }

    /** Whether the request removes the manual classification. */
    public boolean clears() {
        return type.isEmpty() && categoryId.isEmpty();
    }
}
