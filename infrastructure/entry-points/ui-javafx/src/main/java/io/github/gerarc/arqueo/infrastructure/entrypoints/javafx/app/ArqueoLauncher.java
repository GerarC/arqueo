package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.InvalidOptionsException;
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
        try {
            LaunchOptions.parse(Arrays.asList(args));
        } catch (InvalidOptionsException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
        Application.launch(ArqueoApplication.class, args);
    }
}
