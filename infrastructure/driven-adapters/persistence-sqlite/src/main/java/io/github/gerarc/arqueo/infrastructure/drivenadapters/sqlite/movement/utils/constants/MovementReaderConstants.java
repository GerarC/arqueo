package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.repository.MovementReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.utils.constants.EffectiveClassificationConstants;

/** Constants of {@link MovementReader}. */
public final class MovementReaderConstants {

    private MovementReaderConstants() {
    }

    public static final String LINE_SELECT =
            "SELECT s.id, d.id, d.sha256, s.period_from, ms.row_ordinal, m.id, m.account_id, m.booking_date,"
                    + " m.amount, m.currency, ms.description, ms.balance_after, ms.balance_currency,"
                    + " ms.page, ms.line, " + EffectiveClassificationConstants.TYPE + ","
                    + " " + EffectiveClassificationConstants.IN_TRANSFER + ", " + EffectiveClassificationConstants.CATEGORY
                    + " FROM movement_source ms"
                    + " JOIN movement m ON m.id = ms.movement_id"
                    + " JOIN statement s ON s.id = ms.statement_id"
                    + " JOIN document d ON d.id = s.document_id"
                    + EffectiveClassificationConstants.JOIN
                    + " WHERE ms.deleted_at IS NULL AND m.deleted_at IS NULL AND s.deleted_at IS NULL"
                    + " AND d.deleted_at IS NULL AND d.status = 'IMPORTED'"
                    + " AND s.period_from <= ? AND s.period_to >= ?";

    public static final String ACCOUNT_FILTER = " AND s.account_id = ?";

    public static final String LINE_ORDER = " ORDER BY s.period_from, d.sha256, s.ordinal, ms.row_ordinal";
}
