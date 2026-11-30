package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.DocumentVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.DuplicateVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.FlaggedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.IssueVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.JumpVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.StatementVm;
import java.util.List;

/**
 * What the Documents, Reconciliation and Audit views show, with every text already translated.
 *
 * @param documents          every live document
 * @param issues             every finding of the documents
 * @param statements         the statements of the range
 * @param jumps              balance continuity breaks
 * @param duplicates         possible duplicate movements
 * @param unclassified       movements without a type
 * @param withoutSource      movements no live source backs
 * @param alerts             how many things need attention (the health pill)
 * @param errorIssues        findings of severity error
 * @param rejectedDocuments  documents that were not imported
 * @param unchainedStatements statements whose figures do not chain
 * @param severe             whether something is serious (a jump or an error finding)
 */
public record AuditVm(
        List<DocumentVm> documents,
        List<IssueVm> issues,
        List<StatementVm> statements,
        List<JumpVm> jumps,
        List<DuplicateVm> duplicates,
        List<FlaggedVm> unclassified,
        List<FlaggedVm> withoutSource,
        int alerts,
        int errorIssues,
        int rejectedDocuments,
        int unchainedStatements,
        boolean severe) {
}
