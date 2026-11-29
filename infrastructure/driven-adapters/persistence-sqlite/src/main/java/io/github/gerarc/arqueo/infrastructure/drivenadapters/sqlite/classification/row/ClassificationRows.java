package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.row;

/** The row records of the classification tables and reads, as stored (text columns, nullable ones are null). */
public final class ClassificationRows {

    private ClassificationRows() {
    }

    /** A row of the category table. */
    public record CategoryRow(String id, String key, String name, String kind, boolean builtin) {
    }

    /** A row of the classification_rule table. */
    public record RuleRow(String id, int priority, boolean enabled, boolean builtin, String matchMode, String pattern,
            String accountKind, String institution, String sign, String transactionType, String categoryId) {
    }

    /** A live movement the rules may classify, joined with its account. */
    public record CandidateRow(String movementId, String accountKind, String institution, String amount,
            String descriptionKey) {
    }

    /** A row of the movement_classification table that comes from a rule. */
    public record RuleClassificationRow(String movementId, String transactionType, String categoryId,
            String ruleId) {
    }

    /** A live movement whose effective type is unclassified; the description is the primary source's. */
    public record UnclassifiedRow(String movementId, String accountId, String bookingDate, String amount,
            String currency, String description) {
    }
}
