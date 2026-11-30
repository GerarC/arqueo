package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.repository.TransferMatchRepository;

/** Constants of {@link TransferMatchRepository}. */
public final class TransferMatchRepositoryConstants {

    private TransferMatchRepositoryConstants() {
    }

    public static final String LIVE_SOURCE_SELECT =
            "SELECT m.id, m.account_id, m.booking_date, m.amount, m.currency, ms.description, ms.balance_after,"
                    + " ms.balance_currency, d.sha256, ms.page, ms.line"
                    + " FROM movement_source ms"
                    + " JOIN movement m ON m.id = ms.movement_id"
                    + " JOIN statement s ON s.id = ms.statement_id"
                    + " JOIN document d ON d.id = s.document_id"
                    + " WHERE ms.deleted_at IS NULL AND m.deleted_at IS NULL AND s.deleted_at IS NULL"
                    + " AND d.deleted_at IS NULL AND d.status = 'IMPORTED' AND m.id = ?"
                    + " ORDER BY s.period_from, d.sha256, ms.row_ordinal";
}
