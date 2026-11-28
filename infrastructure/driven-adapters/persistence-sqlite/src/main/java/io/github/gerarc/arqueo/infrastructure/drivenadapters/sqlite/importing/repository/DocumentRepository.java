package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.repository;

import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.row.DocumentRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.row.IssueRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import java.sql.Connection;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** SQL for the document and issue tables. The caller owns the transaction. */
public final class DocumentRepository {

    private final Connection connection;

    public DocumentRepository(Connection connection) {
        this.connection = connection;
    }

    /** The document with the hash unless it is soft-deleted. */
    public Optional<DocumentRow> findLiveBySha256(String sha256) {
        return Jdbc.query(connection,
                        "SELECT id, sha256, status, parser_id, attempts FROM document"
                                + " WHERE sha256 = ? AND deleted_at IS NULL",
                        rs -> new DocumentRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                                rs.getInt(5)),
                        sha256)
                .stream()
                .findFirst();
    }

    /**
     * Inserts the document, or updates the existing row with the same id: status and parser change, attempts and
     * version go up and a soft-deleted document comes back to life.
     */
    public void upsert(UUID id, String sha256, DocumentStatus status, String parserId, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "INSERT INTO document (id, sha256, status, parser_id, attempts, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, 1, ?, ?, 1)"
                        + " ON CONFLICT(id) DO UPDATE SET status = excluded.status, parser_id = excluded.parser_id,"
                        + " attempts = document.attempts + 1, updated_at = excluded.updated_at,"
                        + " version = document.version + 1, deleted_at = NULL",
                id.toString(), sha256, status, parserId, now, now);
    }

    /** Tombstones the live issues of the document and inserts the given ones. */
    public void replaceIssues(UUID documentId, List<IssueRow> issues, Instant at) {
        String now = at.toString();
        List<String> live = Jdbc.query(connection,
                "SELECT id FROM document_issue WHERE document_id = ? AND deleted_at IS NULL",
                rs -> rs.getString(1), documentId.toString());
        for (String issueId : live) {
            Jdbc.execute(connection,
                    "UPDATE document_issue SET deleted_at = ?, updated_at = ?, version = version + 1 WHERE id = ?",
                    now, now, issueId);
        }
        for (IssueRow issue : issues) {
            Jdbc.execute(connection,
                    "INSERT INTO document_issue (id, document_id, severity, code, ordinal, created_at, updated_at,"
                            + " version) VALUES (?, ?, ?, ?, ?, ?, ?, 1)",
                    issue.id(), issue.documentId(), issue.severity(), issue.code(), issue.ordinal(), now, now);
            issue.params().forEach((key, value) -> Jdbc.execute(connection,
                    "INSERT INTO document_issue_param (issue_id, key, value) VALUES (?, ?, ?)",
                    issue.id(), key, value));
        }
    }

    /** Live FAILED and UNSUPPORTED documents, each with its live ERROR issue code, ordered by hash. */
    public List<RejectedRow> findRejected() {
        return Jdbc.query(connection,
                "SELECT d.id, d.sha256, d.status, d.parser_id, d.attempts, i.id, i.code"
                        + " FROM document d JOIN document_issue i ON i.document_id = d.id"
                        + " AND i.severity = 'ERROR' AND i.deleted_at IS NULL"
                        + " WHERE d.deleted_at IS NULL AND d.status IN ('FAILED', 'UNSUPPORTED')"
                        + " ORDER BY d.sha256, i.ordinal",
                rs -> new RejectedRow(
                        new DocumentRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                                rs.getInt(5)),
                        rs.getString(6),
                        rs.getString(7)));
    }

    public Map<String, String> findParams(String issueId) {
        Map<String, String> params = new LinkedHashMap<>();
        Jdbc.query(connection,
                "SELECT key, value FROM document_issue_param WHERE issue_id = ? ORDER BY key",
                rs -> params.put(rs.getString(1), rs.getString(2)), issueId);
        return params;
    }

    /** A rejected document with the id and code of its ERROR issue. */
    public record RejectedRow(DocumentRow document, String issueId, String code) {
    }
}
