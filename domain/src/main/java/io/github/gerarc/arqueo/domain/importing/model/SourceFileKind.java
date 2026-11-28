package io.github.gerarc.arqueo.domain.importing.model;

/** What a source file turned out to be. */
public enum SourceFileKind {
    /** The content starts like a PDF. */
    PDF,
    /** A readable file that is not a PDF. */
    NOT_PDF,
    /** The file could not be read. */
    UNREADABLE
}
