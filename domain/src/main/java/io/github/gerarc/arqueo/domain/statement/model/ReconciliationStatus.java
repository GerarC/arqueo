package io.github.gerarc.arqueo.domain.statement.model;

/** Whether the figures of a statement add up. */
public enum ReconciliationStatus {
    /** Every check of the statement passed. */
    RECONCILED,
    /** A check failed: the document is recorded as failed and never imported silently. */
    NOT_RECONCILED,
    /** The format offers nothing to check against. */
    UNVERIFIABLE
}
