package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.repository.StatementReader;

/** Constants of {@link StatementReader}. */
public final class StatementReaderConstants {

    private StatementReaderConstants() {
    }

    public static final String HEAD_SELECT =
            "SELECT s.id, s.document_id, d.sha256, s.parser_id, s.kind, s.period_from, s.period_to,"
                    + " s.reconciliation, a.id, a.institution_code, a.kind, a.last4, a.number_hash, d.read_again_at"
                    + " FROM statement s"
                    + " JOIN document d ON d.id = s.document_id"
                    + " JOIN account a ON a.id = s.account_id"
                    + " WHERE s.deleted_at IS NULL AND d.deleted_at IS NULL AND d.status = 'IMPORTED'";
}
