package io.github.gerarc.arqueo.uikit.component.organism.utils.constants;

import io.github.gerarc.arqueo.uikit.component.organism.CommandPalette;

/** Constants of {@link CommandPalette}. */
public final class CommandPaletteConstants {

    private CommandPaletteConstants() {
    }

    public static final double WIDTH = 560;

    public static final double LIST_HEIGHT = 340;

    public static final double TOP_MARGIN = 90;

    /** Match quality, lower is better: the word starts a word of the command. */
    public static final int SCORE_WORD_START = 0;
    /** The word is inside the text of the command. */
    public static final int SCORE_CONTAINED = 1;
    /** The letters of the word appear in order, with others between them. */
    public static final int SCORE_SCATTERED = 2;

    /** How far PageUp and PageDown move in the list. */
    public static final int PAGE_STEP = 6;
}
