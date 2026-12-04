package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model;

/** How printing the content of a view ended. */
public enum PrintResult {
    /** The system has no printer to offer. */
    NO_PRINTER,
    /** The user closed the print dialog. */
    CANCELLED,
    /** The page was sent to the printer. */
    DONE,
    /** The printer refused the page. */
    FAILED
}
