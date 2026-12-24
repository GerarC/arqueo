package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.repository;

import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.model.RejectedRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.row.DocumentRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.row.IssueRow;

import java.time.Instant;
import java.util.*;

/** SQL for the document and issue tables. The caller owns the transaction. */
public final class DocumentRepository {

    private final Handle handle;

    public DocumentRepository(Handle handle) {
        this.handle = handle;
    }

    /** The document with the hash unless it is soft-deleted. */
    public Optional<DocumentRow> findLiveBySha256(String sha256) {
        return handle.select("SELECT id, sha256, status, parser_id, attempts, parser_revision FROM document"
                                + " WHERE sha256 = ? AND deleted_at IS NULL", sha256).map((rs, ctx) -> new DocumentRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                                rs.getInt(5), rs.getInt(6))).list()
                .stream()
                .findFirst();
    }

    /**
     * Inserts the document, or updates the existing row with the same id: status and parser change, attempts and
     * version go up and a soft-deleted document comes back to life.
     */
    public void setRevision(UUID id, int revision) {
        handle.execute("UPDATE document SET parser_revision = ? WHERE id = ?", revision, id.toString());
    }

    public void markReadAgain(UUID id, int revision, Instant at) {
        String now = at.toString();
        handle.execute("UPDATE document SET parser_revision = ?, read_again_at = ?,"
                + " read_again_count = read_again_count + 1, updated_at = ?, version = version + 1 WHERE id = ?",
                revision, now, now, id.toString());
    }

    public void upsert(UUID id, String sha256, DocumentStatus status, String parserId, Instant at) {
        String now = at.toString();
        handle.execute("INSERT INTO document (id, sha256, status, parser_id, attempts, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, 1, ?, ?, 1)"
                        + " ON CONFLICT(id) DO UPDATE SET status = excluded.status, parser_id = excluded.parser_id,"
                        + " attempts = document.attempts + 1, updated_at = excluded.updated_at,"
                        + " version = document.version + 1, deleted_at = NULL", id.toString(), sha256, status, parserId, now, now);
    }

    /** Tombstones the live issues of the document and inserts the given ones. */
    public void replaceIssues(UUID documentId, List<IssueRow> issues, Instant at) {
        String now = at.toString();
        List<String> live = handle.select("SELECT id FROM document_issue WHERE document_id = ? AND deleted_at IS NULL", documentId.toString()).map((rs, ctx) -> rs.getString(1)).list();
        for (String issueId : live) {
            handle.execute("UPDATE document_issue SET deleted_at = ?, updated_at = ?, version = version + 1 WHERE id = ?", now, now, issueId);
        }
        for (IssueRow issue : issues) {
            handle.execute("INSERT INTO document_issue (id, document_id, severity, code, ordinal, created_at, updated_at,"
                            + " version) VALUES (?, ?, ?, ?, ?, ?, ?, 1)", issue.id(), issue.documentId(), issue.severity(), issue.code(), issue.ordinal(), now, now);
            issue.params().forEach((key, value) -> handle.execute("INSERT INTO document_issue_param (issue_id, key, value) VALUES (?, ?, ?)", issue.id(), key, value));
        }
    }

    /** Live FAILED and UNSUPPORTED documents, each with its live ERROR issue code, ordered by hash. */
    public List<RejectedRow> findRejected() {
        return handle.select("SELECT d.id, d.sha256, d.status, d.parser_id, d.attempts, i.id, i.code, d.parser_revision"
                        + " FROM document d JOIN document_issue i ON i.document_id = d.id"
                        + " AND i.severity = 'ERROR' AND i.deleted_at IS NULL"
                        + " WHERE d.deleted_at IS NULL AND d.status IN ('FAILED', 'UNSUPPORTED')"
                        + " ORDER BY d.sha256, i.ordinal").map((rs, ctx) -> new RejectedRow(
                        new DocumentRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                                rs.getInt(5), rs.getInt(8)),
                        rs.getString(6),
                        rs.getString(7))).list();
    }

    public Map<String, String> findParams(String issueId) {
        Map<String, String> params = new LinkedHashMap<>();
        handle.select("SELECT key, value FROM document_issue_param WHERE issue_id = ? ORDER BY key", issueId).map((rs, ctx) -> params.put(rs.getString(1), rs.getString(2))).list();
        return params;
    }
}
