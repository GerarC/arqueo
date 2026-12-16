package io.github.gerarc.arqueo.domain.extraction.model;

/** Why the extraction failed. */
public enum Reason {
    /** The file is protected and no password was available. */
    PASSWORD_REQUIRED,
    /** The file is protected and none of the passwords tried opened it. */
    WRONG_PASSWORD,
    /** The file opened, but its permissions forbid extracting text. */
    EXTRACTION_NOT_PERMITTED,
    /** The file is damaged or is not a readable PDF. */
    UNREADABLE_PDF
}
