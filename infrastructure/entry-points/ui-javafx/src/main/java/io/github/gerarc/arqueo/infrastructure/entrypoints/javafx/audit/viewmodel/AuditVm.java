package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel;

import io.github.gerarc.arqueo.uikit.theme.Tone;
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

    /** A document of the store. */
    public record DocumentVm(String shaPrefix, String statusText, Tone statusTone, String parserText, int attempts) {
    }

    /** A finding about a document. */
    public record IssueVm(String shaPrefix, String severityText, Tone severityTone, String text) {
    }

    /** A statement with its reconciliation figures. */
    public record StatementVm(String periodText, String accountLabel, String kindText, String parserText,
            String reconciliationText, Tone reconciliationTone, String shaPrefix, String openingText,
            String netText, String closingText, String differenceText, String chainText, Tone chainTone) {
    }

    /** A break in the printed balances. */
    public record JumpVm(String dateText, String accountLabel, String description, String expectedText,
            String printedText, String differenceText) {
    }

    /** Movements that may be one read twice. */
    public record DuplicateVm(String dateText, String accountLabel, String description, String amountText,
            int count) {
    }

    /** A movement the audit lists. */
    public record FlaggedVm(String dateText, String accountLabel, String description, String typeText,
            String amountText) {
    }
}
