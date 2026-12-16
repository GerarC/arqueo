package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.EffectiveClassification;

/** Constants of {@link EffectiveClassification}. */
public final class EffectiveClassificationConstants {

    private EffectiveClassificationConstants() {
    }

    /** Brings in the classification row of the movement, if it has a live one. */
    public static final String JOIN =
            " LEFT JOIN movement_classification mc ON mc.movement_id = m.id AND mc.deleted_at IS NULL";

    /**
     * Whether the movement is one side of an active internal transfer (a boolean expression). One lookup per side,
     * so each uses its own index; a single OR over both columns made SQLite scan the whole table for every movement.
     */
    public static final String IN_TRANSFER =
            "(" + matchOn("outflow_movement_id") + " OR " + matchOn("inflow_movement_id") + ")";

    /** The effective type (a text expression). */
    public static final String TYPE =
            "(CASE WHEN mc.origin = 'MANUAL' AND mc.transaction_type IS NOT NULL THEN mc.transaction_type"
                    + " WHEN " + IN_TRANSFER + " THEN 'INTERNAL_TRANSFER'"
                    + " WHEN mc.origin IN ('RULE', 'PLUGIN') AND mc.transaction_type IS NOT NULL THEN mc.transaction_type"
                    + " ELSE m.type END)";

    /** The effective category id, or null when the movement has none (a text expression). */
    public static final String CATEGORY =
            "(CASE WHEN mc.origin = 'MANUAL' AND mc.category_id IS NOT NULL THEN mc.category_id"
                    + " WHEN " + IN_TRANSFER + " THEN NULL"
                    + " WHEN mc.origin IN ('RULE', 'PLUGIN') THEN mc.category_id"
                    + " ELSE NULL END)";

    private static String matchOn(String column) {
        return "EXISTS (SELECT 1 FROM transfer_match t WHERE t.status = 'ACTIVE' AND t.deleted_at IS NULL"
                + " AND t." + column + " = m.id)";
    }
}
