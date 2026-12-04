package io.github.gerarc.arqueo.uikit.theme;

import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.FontsConstants.DEFAULT_SIZE;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.FontsConstants.FILES;

/** Loads the bundled static TTF fonts once; when one cannot be loaded the system fonts are used. */
public final class Fonts {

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
            } catch (IOException | RuntimeException _) {
                // The system font is used instead.
            }
        }
    }
}
