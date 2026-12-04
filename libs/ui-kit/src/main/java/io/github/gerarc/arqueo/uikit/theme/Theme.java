package io.github.gerarc.arqueo.uikit.theme;

import javafx.application.Application;
import javafx.scene.Scene;

import java.util.Objects;

/** Entry point of the look: delegates to the {@link ThemeManager} with its current variant. */
public final class Theme {

    private Theme() {
    }

    /** Sets the AtlantaFX base of the current theme as the user agent stylesheet of the application. */
    public static void apply(Application application) {
        Objects.requireNonNull(application, "application");
        ThemeManager.instance().applyUserAgent();
    }

    /** Registers the scene: it gets the kit and theme stylesheets and follows later theme changes. */
    public static void apply(Scene scene) {
        ThemeManager.instance().register(scene);
    }
}
