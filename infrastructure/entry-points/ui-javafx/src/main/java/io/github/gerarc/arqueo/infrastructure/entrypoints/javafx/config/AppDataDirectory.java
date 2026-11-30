package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.AppDataDirectoryConstants.APP_FOLDER;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.AppDataDirectoryConstants.DATABASE_FILE_NAME;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

/** Decides where the application keeps its database on each operating system. */
public final class AppDataDirectory {

    private AppDataDirectory() {
    }

    /**
     * Pure rule for the default database file.
     *
     * <ul>
     *   <li>Windows: {@code %LOCALAPPDATA%\Arqueo\arqueo.db}, else {@code <home>\AppData\Local\Arqueo}.
     *   <li>macOS: {@code ~/Library/Application Support/Arqueo/arqueo.db}.
     *   <li>Otherwise: {@code $XDG_DATA_HOME/arqueo/arqueo.db}, else {@code ~/.local/share/arqueo/arqueo.db}.
     * </ul>
     */
    public static Path defaultDatabaseFile(Map<String, String> env, String osName, Path userHome) {
        String os = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        if (os.contains("mac") || os.contains("darwin")) {
            return userHome.resolve("Library").resolve("Application Support")
                    .resolve(APP_FOLDER).resolve(DATABASE_FILE_NAME);
        }
        if (os.startsWith("windows")) {
            String localAppData = env.get("LOCALAPPDATA");
            Path base = isSet(localAppData) ? Path.of(localAppData) : userHome.resolve("AppData").resolve("Local");
            return base.resolve(APP_FOLDER).resolve(DATABASE_FILE_NAME);
        }
        String xdgDataHome = env.get("XDG_DATA_HOME");
        Path base = isSet(xdgDataHome) ? Path.of(xdgDataHome) : userHome.resolve(".local").resolve("share");
        return base.resolve(APP_FOLDER.toLowerCase(Locale.ROOT)).resolve(DATABASE_FILE_NAME);
    }

    /** The default database file for the running system. */
    public static Path forCurrentSystem() {
        return defaultDatabaseFile(System.getenv(), System.getProperty("os.name"), Path.of(System.getProperty("user.home")));
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }
}
