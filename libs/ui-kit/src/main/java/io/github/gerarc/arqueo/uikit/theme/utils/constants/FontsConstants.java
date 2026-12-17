package io.github.gerarc.arqueo.uikit.theme.utils.constants;

import io.github.gerarc.arqueo.uikit.theme.Fonts;

/** Constants of {@link Fonts}. */
public final class FontsConstants {

    private FontsConstants() {
    }

    /**
     * Caskaydia Cove Nerd Font "Mono" (SIL OFL 1.1), the only typeface of the application. JavaFX reads only static
     * TTF files, so the regular and the bold weight are listed one by one.
     */
    public static final String[] FILES = {
        "CaskaydiaCoveNerdFontMono-Regular.ttf", "CaskaydiaCoveNerdFontMono-Bold.ttf"
    };

    /** The family name JavaFX gives the bundled monospaced font (the family of the whole interface). */
    public static final String MONOSPACE_FAMILY = "CaskaydiaCove NFM";

    public static final double DEFAULT_SIZE = 12;
}
