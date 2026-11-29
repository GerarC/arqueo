package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row;

/** A live finding of a live document, as stored (parameters are read apart, by issue id). */
public record AuditIssueRow(String id, String sha256, String severity, String code) {
}
