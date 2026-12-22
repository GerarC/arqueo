package io.github.gerarc.arqueo.application.importing.utils.constants;

import io.github.gerarc.arqueo.application.importing.usecase.ImportStatementsUseCase;

import java.util.Set;

/** Constants of {@link ImportStatementsUseCase}. */
public final class ImportStatementsUseCaseConstants {

    private ImportStatementsUseCaseConstants() {
    }

    public static final String SHA_MISMATCH = "import.shaMismatch";

    public static final String UNEXPECTED_ERROR = "import.unexpectedError";

    public static final String MOVEMENTS_DIFFER = "readAgainMovementsDiffer";
    public static final String NOT_RECONCILED = "import.notReconciled";

    public static final String NO_PARSER_CODE = "statement.unsupported";

    public static final String NOT_A_PDF_CODE = "import.notAPdf";

    /**
     * Failure parameters that may appear in a log line: positions and names of checks. The others are left out on
     * purpose: reconciliation failures carry the expected and actual amounts, and some carry text of the document.
     */
    public static final Set<String> LOGGABLE_PARAMS =
            Set.of("page", "line", "check", "field", "part", "exception", "max");

    /** How many stack frames of an unexpected error are logged (never its message, which may hold document text). */
    public static final int LOGGED_STACK_FRAMES = 5;

    /** Stages of the import of one file, used only in log lines. */
    public static final String STAGE_EXTRACT = "extract";

    public static final String STAGE_SELECT_PARSER = "select-parser";

    public static final String STAGE_PARSE = "parse";

    public static final String STAGE_RECONCILE = "reconcile";

    /** Parser shown in a log line before one has been chosen. */
    public static final String NO_PARSER = "none";
}
