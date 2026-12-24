package io.github.gerarc.arqueo.application.importing.utils.constants;

/** Codes and log stages of the import of statement PDFs. */
public final class ImportStatementsUseCaseConstants {

    private ImportStatementsUseCaseConstants() {
    }

    public static final String SHA_MISMATCH = "import.shaMismatch";

    public static final String UNEXPECTED_ERROR = "import.unexpectedError";

    public static final String MOVEMENTS_DIFFER = "readAgainMovementsDiffer";
    public static final String NOT_RECONCILED = "import.notReconciled";

    public static final String NO_PARSER_CODE = "statement.unsupported";

    public static final String NOT_A_PDF_CODE = "import.notAPdf";

    /** Stages of the import of one file, used only in log lines. */
    public static final String STAGE_EXTRACT = "extract";

    public static final String STAGE_SELECT_PARSER = "select-parser";

    public static final String STAGE_PARSE = "parse";

    public static final String STAGE_RECONCILE = "reconcile";

    /** Parser shown in a log line before one has been chosen. */
    public static final String NO_PARSER = "none";
}
