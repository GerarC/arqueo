package io.github.gerarc.arqueo.application.importing.utils.constants;

import io.github.gerarc.arqueo.application.importing.usecase.ImportStatementsUseCase;

/** Constants of {@link ImportStatementsUseCase}. */
public final class ImportStatementsUseCaseConstants {

    private ImportStatementsUseCaseConstants() {
    }

    public static final String SHA_MISMATCH = "import.shaMismatch";

    public static final String UNEXPECTED_ERROR = "import.unexpectedError";

    public static final String NOT_RECONCILED = "import.notReconciled";

    public static final String NO_PARSER_CODE = "statement.unsupported";

    public static final String NOT_A_PDF_CODE = "import.notAPdf";
}
