package io.github.gerarc.arqueo.domain.importing.model;

/** Why a file was not imported although nothing went wrong with it. */
public enum UnsupportedReason {
    /** No parser recognises the content. */
    NO_PARSER,
    /** The file is not a PDF (or cannot be read at all). */
    NOT_A_PDF
}
