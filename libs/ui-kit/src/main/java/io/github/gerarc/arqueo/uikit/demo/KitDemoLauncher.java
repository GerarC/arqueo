package io.github.gerarc.arqueo.uikit.demo;

import javafx.application.Application;

/**
 * Entry point of the component gallery. It is a plain class because starting directly from an
 * {@code Application} subclass fails when JavaFX is on the class path instead of the module path.
 * Usage: {@code gradlew :libs:ui-kit:kitDemo [--args="--check-startup"]}.
 */
public final class KitDemoLauncher {

    private KitDemoLauncher() {
    }

    public static void main(String[] args) {
        Application.launch(KitDemoApplication.class, args);
    }
}
