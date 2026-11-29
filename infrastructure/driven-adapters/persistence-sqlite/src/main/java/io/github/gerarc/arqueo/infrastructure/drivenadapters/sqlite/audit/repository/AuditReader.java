package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.repository;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row.AuditDocumentRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row.AuditIssueRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row.FlaggedRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.EffectiveClassification;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** SQL of the audit reads. */
public final class AuditReader {

    private static final String LIVE_SOURCE =
            " FROM movement_source ms"
                    + " JOIN statement s ON s.id = ms.statement_id"
                    + " JOIN document d ON d.id = s.document_id"
                    + " WHERE ms.movement_id = m.id AND ms.deleted_at IS NULL AND s.deleted_at IS NULL"
                    + " AND d.deleted_at IS NULL AND d.status = 'IMPORTED'";
    private static final String FLAGGED_COLUMNS =
            "SELECT m.account_id, m.booking_date, m.amount, m.currency, " + EffectiveClassification.TYPE + ","
                    + " COALESCE((SELECT ms.description" + LIVE_SOURCE
                    + " ORDER BY s.period_from, d.sha256, ms.row_ordinal LIMIT 1), '')"
                    + " FROM movement m" + EffectiveClassification.JOIN + " WHERE m.deleted_at IS NULL";

    private final Connection connection;

    public AuditReader(Connection connection) {
        this.connection = connection;
    }

    public List<AuditDocumentRow> findDocuments() {
        return Jdbc.query(connection,
                "SELECT sha256, status, parser_id, attempts FROM document WHERE deleted_at IS NULL"
                        + " ORDER BY status, sha256",
                rs -> new AuditDocumentRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4)));
    }

    public List<AuditIssueRow> findIssues() {
        return Jdbc.query(connection,
                "SELECT i.id, d.sha256, i.severity, i.code FROM document_issue i"
                        + " JOIN document d ON d.id = i.document_id"
                        + " WHERE i.deleted_at IS NULL AND d.deleted_at IS NULL ORDER BY d.sha256, i.ordinal",
                rs -> new AuditIssueRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)));
    }

    /** The parameters of every live finding, by issue id. */
    public Map<String, Map<String, String>> findIssueParams() {
        Map<String, Map<String, String>> params = new HashMap<>();
        Jdbc.query(connection,
                "SELECT p.issue_id, p.key, p.value FROM document_issue_param p"
                        + " JOIN document_issue i ON i.id = p.issue_id WHERE i.deleted_at IS NULL",
                rs -> params.computeIfAbsent(rs.getString(1), id -> new HashMap<>())
                        .put(rs.getString(2), rs.getString(3)));
        return params;
    }

    /** Live movements of the inclusive range (ISO dates) typed UNCLASSIFIED that have a live source. */
    public List<FlaggedRow> findUnclassified(String from, String to) {
        return Jdbc.query(connection,
                FLAGGED_COLUMNS + " AND " + EffectiveClassification.TYPE + " = 'UNCLASSIFIED' AND m.booking_date >= ? AND m.booking_date <= ?"
                        + " AND EXISTS (SELECT 1" + LIVE_SOURCE + ") ORDER BY m.booking_date DESC, m.id",
                AuditReader::flagged, from, to);
    }

    public List<FlaggedRow> findWithoutLiveSource() {
        return Jdbc.query(connection,
                FLAGGED_COLUMNS + " AND NOT EXISTS (SELECT 1" + LIVE_SOURCE + ") ORDER BY m.booking_date DESC, m.id",
                AuditReader::flagged);
    }

    private static FlaggedRow flagged(ResultSet rs) throws SQLException {
        return new FlaggedRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getString(6));
    }
}
