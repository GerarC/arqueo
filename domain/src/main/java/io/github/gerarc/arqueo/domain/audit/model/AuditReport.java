package io.github.gerarc.arqueo.domain.audit.model;

import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue.Severity;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import java.util.List;
import java.util.Objects;

/**
 * Everything the Documents, Reconciliation and Audit views show.
 *
 * @param documents         every live document
 * @param issues            every live finding about the documents
 * @param statements        the statements whose period overlaps the range
 * @param jumps             balance continuity breaks inside those statements
 * @param duplicates        possible duplicate movements booked in the range
 * @param unclassified      movements booked in the range that have no type
 * @param withoutLiveSource movements none of whose sources is live
 */
public record AuditReport(
        List<AuditDocument> documents,
        List<AuditIssue> issues,
        List<StatementCheck> statements,
        List<BalanceJump> jumps,
        List<DuplicateGroup> duplicates,
        List<FlaggedMovement> unclassified,
        List<FlaggedMovement> withoutLiveSource) {

    public AuditReport {
        documents = List.copyOf(Objects.requireNonNull(documents, "documents"));
        issues = List.copyOf(Objects.requireNonNull(issues, "issues"));
        statements = List.copyOf(Objects.requireNonNull(statements, "statements"));
        jumps = List.copyOf(Objects.requireNonNull(jumps, "jumps"));
        duplicates = List.copyOf(Objects.requireNonNull(duplicates, "duplicates"));
        unclassified = List.copyOf(Objects.requireNonNull(unclassified, "unclassified"));
        withoutLiveSource = List.copyOf(Objects.requireNonNull(withoutLiveSource, "withoutLiveSource"));
    }

    /** Findings of severity ERROR. */
    public int errorIssues() {
        return (int) issues.stream().filter(issue -> issue.severity() == Severity.ERROR).count();
    }

    /** Documents that were not imported (failed or unsupported). */
    public int rejectedDocuments() {
        return (int) documents.stream().filter(document -> document.status() != DocumentStatus.IMPORTED).count();
    }

    /** Statements whose figures do not chain. */
    public int unchainedStatements() {
        return (int) statements.stream().filter(statement -> !statement.chains()).count();
    }

    /**
     * How many things need attention: balance jumps, possible duplicates, movements without a live source,
     * error findings and rejected documents. Untyped movements are not counted: until the classification rules
     * exist almost every movement is untyped.
     */
    public int alerts() {
        return jumps.size() + duplicates.size() + withoutLiveSource.size() + errorIssues() + rejectedDocuments();
    }

    /** Whether something is serious: a balance jump or an error finding. */
    public boolean severe() {
        return !jumps.isEmpty() || errorIssues() > 0;
    }
}
