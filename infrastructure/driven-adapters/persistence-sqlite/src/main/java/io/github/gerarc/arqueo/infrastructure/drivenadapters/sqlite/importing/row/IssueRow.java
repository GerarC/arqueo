package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.row;

import java.util.Map;

/** A row of the {@code document_issue} table with its {@code document_issue_param} entries. */
public record IssueRow(String id, String documentId, String severity, String code, int ordinal, Map<String, String> params) {

    public IssueRow {
        params = Map.copyOf(params);
    }
}
