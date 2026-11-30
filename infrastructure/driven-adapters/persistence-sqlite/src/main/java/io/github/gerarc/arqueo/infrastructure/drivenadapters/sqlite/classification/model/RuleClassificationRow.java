package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.model;

/** A row of the movement_classification table that comes from a rule. */
public record RuleClassificationRow(String movementId, String transactionType, String categoryId,
        String ruleId) {
}
