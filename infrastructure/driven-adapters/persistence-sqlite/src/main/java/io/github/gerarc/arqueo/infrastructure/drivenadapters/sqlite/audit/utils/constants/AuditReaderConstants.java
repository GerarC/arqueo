package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.repository.AuditReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.utils.constants.EffectiveClassificationConstants;

/** Constants of {@link AuditReader}. */
public final class AuditReaderConstants {

    private AuditReaderConstants() {
    }

    public static final String LIVE_SOURCE =
            " FROM movement_source ms"
                    + " JOIN statement s ON s.id = ms.statement_id"
                    + " JOIN document d ON d.id = s.document_id"
                    + " WHERE ms.movement_id = m.id AND ms.deleted_at IS NULL AND s.deleted_at IS NULL"
                    + " AND d.deleted_at IS NULL AND d.status = 'IMPORTED'";

    public static final String FLAGGED_COLUMNS =
            "SELECT m.account_id, m.booking_date, m.amount, m.currency, " + EffectiveClassificationConstants.TYPE + ","
                    + " COALESCE((SELECT ms.description" + LIVE_SOURCE
                    + " ORDER BY s.period_from, d.sha256, ms.row_ordinal LIMIT 1), '')"
                    + " FROM movement m" + EffectiveClassificationConstants.JOIN + " WHERE m.deleted_at IS NULL";
}
