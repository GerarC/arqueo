package io.github.gerarc.arqueo.application.importing.utils.constants;

/** Codes of the import of a file that is not a PDF. */
public final class ImportFileConstants {

    public static final String UNKNOWN_IMPORTER = "import.importer.unknown";
    public static final String NOT_RECONCILED = "import.notReconciled";
    public static final String UNEXPECTED_ERROR = "import.unexpectedError";

    /** Importers of plugins have no revisions. */
    public static final int IMPORTER_REVISION = 1;

    private ImportFileConstants() {
    }
}
