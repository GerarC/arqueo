package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database;

/**
 * The one place that says how the effective type and category of a movement are read (phase 6f). Every query that
 * shows or adds up movements uses these fragments, so no screen can disagree with another.
 *
 * <p>Precedence, highest first: a classification the user set by hand (MANUAL), an active internal-transfer match
 * (type INTERNAL_TRANSFER, no category: it is neutral), the first enabled rule that matched (RULE) and, last, the
 * type the parser read ({@code movement.type}). The type and the category are decided separately: a manual
 * classification that sets only a category leaves the type to the next level.
 *
 * <p>The queries must name the movement table {@code m} and add {@link #JOIN} after their other joins.
 */
public final class EffectiveClassification {

    /** Brings in the classification row of the movement, if it has a live one. */
    public static final String JOIN =
            " LEFT JOIN movement_classification mc ON mc.movement_id = m.id AND mc.deleted_at IS NULL";

    /** Whether the movement is one side of an active internal transfer (a boolean expression). */
    public static final String IN_TRANSFER =
            "EXISTS (SELECT 1 FROM transfer_match t WHERE t.status = 'ACTIVE' AND t.deleted_at IS NULL"
                    + " AND (t.outflow_movement_id = m.id OR t.inflow_movement_id = m.id))";

    /** The effective type (a text expression). */
    public static final String TYPE =
            "(CASE WHEN mc.origin = 'MANUAL' AND mc.transaction_type IS NOT NULL THEN mc.transaction_type"
                    + " WHEN " + IN_TRANSFER + " THEN 'INTERNAL_TRANSFER'"
                    + " WHEN mc.origin = 'RULE' AND mc.transaction_type IS NOT NULL THEN mc.transaction_type"
                    + " ELSE m.type END)";

    /** The effective category id, or null when the movement has none (a text expression). */
    public static final String CATEGORY =
            "(CASE WHEN mc.origin = 'MANUAL' AND mc.category_id IS NOT NULL THEN mc.category_id"
                    + " WHEN " + IN_TRANSFER + " THEN NULL"
                    + " WHEN mc.origin = 'RULE' THEN mc.category_id"
                    + " ELSE NULL END)";

    private EffectiveClassification() {
    }
}
