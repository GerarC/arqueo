package io.github.gerarc.arqueo.domain.importing.model;

/** State of a document in the store. */
public enum DocumentStatus {
    /** Its statement was stored. */
    IMPORTED,
    /** It could not be read, parsed or reconciled. */
    FAILED,
    /** Nothing can read it (no parser, not a PDF). */
    UNSUPPORTED
}
