package io.github.gerarc.arqueo.uikit.theme.utils.constants;

import io.github.gerarc.arqueo.uikit.theme.Fonts;

/** Constants of {@link Fonts}. */
public final class FontsConstants {

    private FontsConstants() {
    }

    /**
     * Inter (SIL OFL 1.1) for text and Caskaydia Cove Nerd Font "Mono" (SIL OFL 1.1) for amounts and codes. JavaFX reads
     * only static TTF files; "Inter SemiBold" is its own family there (name id 1).
     */
    public static final String[] FILES = {
        "Inter-Regular.ttf", "Inter-SemiBold.ttf", "Inter-Bold.ttf",
        "CaskaydiaCoveNerdFontMono-Regular.ttf", "CaskaydiaCoveNerdFontMono-Bold.ttf"
    };

    /** The family name JavaFX gives the bundled monospaced font (used for amounts and codes). */
    public static final String MONOSPACE_FAMILY = "CaskaydiaCove NFM";

    public static final double DEFAULT_SIZE = 12;
}
