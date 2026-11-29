package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row;

/** A live document as stored. */
public record AuditDocumentRow(String sha256, String status, String parserId, int attempts) {
}
