package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.model;

/** A row of the classification_rule table. */
public record RuleRow(String id, int priority, boolean enabled, boolean builtin, String matchMode, String pattern,
        String accountKind, String institution, String sign, String transactionType, String categoryId,
        String minAmount, String maxAmount, Integer dayOfMonth, Integer lastDayOfMonth) {
}
