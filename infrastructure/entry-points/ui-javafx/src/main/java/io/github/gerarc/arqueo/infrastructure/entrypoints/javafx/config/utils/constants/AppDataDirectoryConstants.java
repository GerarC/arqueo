package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants;

/** Constants of {@link AppDataDirectory}. */
public final class AppDataDirectoryConstants {

    private AppDataDirectoryConstants() {
    }

    public static final String DATABASE_FILE_NAME = "arqueo.db";

    public static final String APP_FOLDER = "Arqueo";

    /** Folder of the log files inside the application folder on Windows. */
    public static final String LOG_FOLDER = "logs";

    /** The folder macOS keeps application logs in, under {@code ~/Library}. */
    public static final String MAC_LOGS_FOLDER = "Logs";

    /** System property the launcher sets so that {@code logback.xml} knows where to write. */
    public static final String LOG_DIRECTORY_PROPERTY = "arqueo.log.dir";
}
