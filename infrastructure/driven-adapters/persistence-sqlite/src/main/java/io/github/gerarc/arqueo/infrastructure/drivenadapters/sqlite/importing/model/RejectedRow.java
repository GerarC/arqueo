package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.model;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.row.DocumentRow;

/** A rejected document with the id and code of its ERROR issue. */
public record RejectedRow(DocumentRow document, String issueId, String code) {
}
