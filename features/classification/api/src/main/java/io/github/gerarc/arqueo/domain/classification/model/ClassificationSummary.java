package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.Map;
import java.util.UUID;

/**
 * How many live movements each effective type and category has (counts only).
 *
 * @param byType        movements per effective type
 * @param byCategory    movements per effective category
 * @param uncategorised movements with no effective category
 */
public record ClassificationSummary(Map<TransactionType, Long> byType, Map<UUID, Long> byCategory,
        long uncategorised) {

    public ClassificationSummary {
        byType = Map.copyOf(byType);
        byCategory = Map.copyOf(byCategory);
    }
}
