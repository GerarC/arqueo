package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.mapper;

import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.importing.model.Severity;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.row.DocumentRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.row.IssueRow;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Maps documents and their issues between the domain and the document tables. */
public final class DocumentMapper {

    public KnownDocument toKnown(DocumentRow row) {
        return new KnownDocument(
                UUID.fromString(row.id()),
                row.sha256(),
                DocumentStatus.valueOf(row.status()),
                Optional.ofNullable(row.parserId()),
                row.attempts());
    }

    public DocumentOverview toOverview(DocumentRow row, String code, Map<String, String> params) {
        return new DocumentOverview(
                UUID.fromString(row.id()), row.sha256(), DocumentStatus.valueOf(row.status()), code, params);
    }

    /** One row per issue, numbered in order; ids are random because issues are not extracted facts. */
    public List<IssueRow> toIssueRows(UUID documentId, List<DocumentIssue> issues) {
        List<IssueRow> rows = new ArrayList<>();
        for (int ordinal = 0; ordinal < issues.size(); ordinal++) {
            DocumentIssue issue = issues.get(ordinal);
            rows.add(new IssueRow(
                    UUID.randomUUID().toString(),
                    documentId.toString(),
                    issue.severity().name(),
                    issue.code(),
                    ordinal,
                    issue.params()));
        }
        return rows;
    }

    /** The single ERROR issue of a rejected document. */
    public List<IssueRow> toRejectionRows(UUID documentId, String code, Map<String, String> params) {
        return toIssueRows(documentId, List.of(new DocumentIssue(Severity.ERROR, code, params)));
    }
}
