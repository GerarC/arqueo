package io.github.gerarc.arqueo.uikit.theme;

import atlantafx.base.theme.PrimerLight;
import java.util.Objects;
import javafx.application.Application;
import javafx.scene.Scene;

/** Loads the AtlantaFX theme and the kit stylesheet (design tokens and component styles). */
public final class Theme {

    private static final String TOKENS = "tokens.css";

    private Theme() {
    }

    /** Sets the AtlantaFX PrimerLight theme as the user agent stylesheet of the whole application. */
    public static void apply(Application application) {
        Objects.requireNonNull(application, "application");
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
    }

    /** Applies the theme (when none is set yet) and adds the kit stylesheet to the scene. */
    public static void apply(Scene scene) {
        Objects.requireNonNull(scene, "scene");
        if (Application.getUserAgentStylesheet() == null) {
            Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        }
        String tokens = Objects.requireNonNull(Theme.class.getResource(TOKENS), TOKENS).toExternalForm();
        if (!scene.getStylesheets().contains(tokens)) {
            scene.getStylesheets().add(tokens);
        }
    }
}
