package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.AppDataDirectoryConstants.LOG_DIRECTORY_PROPERTY;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.InvalidOptionsException;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.AppDataDirectory;
import java.util.Arrays;
import javafx.application.Application;

/**
 * Entry point of the desktop application. It is not an {@link Application} subclass on purpose: starting the
 * JVM from such a class on the class path fails with "JavaFX runtime components are missing".
 */
public final class ArqueoLauncher {

    private ArqueoLauncher() {
    }

    public static void main(String[] args) {
        // Must run before the first logger is created: logback.xml reads this property to place the log file.
        if (System.getProperty(LOG_DIRECTORY_PROPERTY) == null) {
            System.setProperty(LOG_DIRECTORY_PROPERTY, AppDataDirectory.logDirectoryForCurrentSystem().toString());
        }
        System.Logger log = System.getLogger(ArqueoLauncher.class.getName());
        log.log(System.Logger.Level.INFO, "Arqueo starting: java {0}, os {1}",
                System.getProperty("java.version"), System.getProperty("os.name"));
        try {
            LaunchOptions.parse(Arrays.asList(args));
        } catch (InvalidOptionsException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
        Application.launch(ArqueoApplication.class, args);
    }
}
