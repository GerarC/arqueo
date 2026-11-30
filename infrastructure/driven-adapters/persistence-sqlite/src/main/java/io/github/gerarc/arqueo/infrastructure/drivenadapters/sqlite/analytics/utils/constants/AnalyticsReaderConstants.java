package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.repository.AnalyticsReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.utils.constants.EffectiveClassificationConstants;

/** Constants of {@link AnalyticsReader}. */
public final class AnalyticsReaderConstants {

    private AnalyticsReaderConstants() {
    }

    public static final String LIVE_SOURCE =
            " FROM movement_source ms"
                    + " JOIN statement s ON s.id = ms.statement_id"
                    + " JOIN document d ON d.id = s.document_id"
                    + " WHERE ms.movement_id = m.id AND ms.deleted_at IS NULL AND s.deleted_at IS NULL"
                    + " AND d.deleted_at IS NULL AND d.status = 'IMPORTED'";

    public static final String SELECT =
            "SELECT m.id, m.account_id, m.booking_date, m.amount, m.currency, " + EffectiveClassificationConstants.TYPE + ","
                    + " " + EffectiveClassificationConstants.IN_TRANSFER + ","
                    + " (SELECT ms.description" + LIVE_SOURCE
                    + " ORDER BY s.period_from, d.sha256, ms.row_ordinal LIMIT 1),"
                    + " " + EffectiveClassificationConstants.CATEGORY
                    + " FROM movement m" + EffectiveClassificationConstants.JOIN
                    + " WHERE m.deleted_at IS NULL AND m.currency = ? AND m.booking_date >= ? AND m.booking_date <= ?"
                    + " AND EXISTS (SELECT 1" + LIVE_SOURCE + ")"
                    + " ORDER BY m.booking_date, m.id";
}
