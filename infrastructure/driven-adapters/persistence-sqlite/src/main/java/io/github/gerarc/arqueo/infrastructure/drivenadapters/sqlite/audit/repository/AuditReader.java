package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.repository;

import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row.AuditDocumentRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row.AuditIssueRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row.FlaggedRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.utils.constants.EffectiveClassificationConstants;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.utils.constants.AuditReaderConstants.FLAGGED_COLUMNS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.utils.constants.AuditReaderConstants.LIVE_SOURCE;

/** SQL of the audit reads. */
public final class AuditReader {

    private final Handle handle;

    public AuditReader(Handle handle) {
        this.handle = handle;
    }

    public List<AuditDocumentRow> findDocuments() {
        return handle.select("SELECT sha256, status, parser_id, attempts FROM document WHERE deleted_at IS NULL"
                        + " ORDER BY status, sha256").map((rs, ctx) -> new AuditDocumentRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4))).list();
    }

    public List<AuditIssueRow> findIssues() {
        return handle.select("SELECT i.id, d.sha256, i.severity, i.code FROM document_issue i"
                        + " JOIN document d ON d.id = i.document_id"
                        + " WHERE i.deleted_at IS NULL AND d.deleted_at IS NULL ORDER BY d.sha256, i.ordinal").map((rs, ctx) -> new AuditIssueRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4))).list();
    }

    /** The parameters of every live finding, by issue id. */
    public Map<String, Map<String, String>> findIssueParams() {
        Map<String, Map<String, String>> params = new HashMap<>();
        handle.select("SELECT p.issue_id, p.key, p.value FROM document_issue_param p"
                        + " JOIN document_issue i ON i.id = p.issue_id WHERE i.deleted_at IS NULL").map((rs, ctx) -> params.computeIfAbsent(rs.getString(1), _ -> new HashMap<>())
                        .put(rs.getString(2), rs.getString(3))).list();
        return params;
    }

    /** Live movements of the inclusive range (ISO dates) typed UNCLASSIFIED that have a live source. */
    public List<FlaggedRow> findUnclassified(String from, String to) {
        return handle.select(FLAGGED_COLUMNS + " AND " + EffectiveClassificationConstants.TYPE + " = 'UNCLASSIFIED' AND m.booking_date >= ? AND m.booking_date <= ?"
                        + " AND EXISTS (SELECT 1" + LIVE_SOURCE + ") ORDER BY m.booking_date DESC, m.id", from, to).map((rs, ctx) -> flagged(rs)).list();
    }

    public List<FlaggedRow> findWithoutLiveSource() {
        return handle.select(FLAGGED_COLUMNS + " AND NOT EXISTS (SELECT 1" + LIVE_SOURCE + ") ORDER BY m.booking_date DESC, m.id").map((rs, ctx) -> flagged(rs)).list();
    }

    private static FlaggedRow flagged(ResultSet rs) throws SQLException {
        return new FlaggedRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getString(6));
    }
}
