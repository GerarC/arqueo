package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * The classification stored for one movement.
 *
 * @param movementId the movement
 * @param type       the type assigned, when present
 * @param categoryId the category assigned, when present
 * @param origin     a rule or the user
 * @param ruleId     the rule that decided it, for the origin RULE
 */
public record MovementClassification(UUID movementId, Optional<TransactionType> type, Optional<UUID> categoryId,
        ClassificationOrigin origin, Optional<UUID> ruleId) {

    public MovementClassification {
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(ruleId, "ruleId");
        if (type.isEmpty() && categoryId.isEmpty()) {
            throw new IllegalArgumentException("a classification assigns a type, a category or both");
        }
    }
}
