package io.github.gerarc.arqueo.uikit.theme;

import java.io.IOException;
import java.io.InputStream;
import javafx.scene.text.Font;

/** Loads the bundled static TTF fonts once; when one cannot be loaded the system fonts are used. */
final class Fonts {

    private static final String[] FILES = {
        "PlusJakartaSans-Regular.ttf", "PlusJakartaSans-Medium.ttf",
        "PlusJakartaSans-SemiBold.ttf", "PlusJakartaSans-Bold.ttf",
        "JetBrainsMono-Regular.ttf", "JetBrainsMono-Medium.ttf", "JetBrainsMono-Bold.ttf"
    };
    private static final double DEFAULT_SIZE = 12;

    private static boolean loaded;

    private Fonts() {
    }

    static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        for (String file : FILES) {
            try (InputStream in = Fonts.class.getResourceAsStream("fonts/" + file)) {
                if (in != null) {
                    Font.loadFont(in, DEFAULT_SIZE);
                }
            } catch (IOException | RuntimeException ignored) {
                // The system font is used instead.
            }
        }
    }
}
