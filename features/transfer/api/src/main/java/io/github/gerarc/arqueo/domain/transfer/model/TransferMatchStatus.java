package io.github.gerarc.arqueo.domain.transfer.model;

/** State of a stored match: a removed match is kept so the same pair is never created again. */
public enum TransferMatchStatus {
    ACTIVE,
    REMOVED
}
