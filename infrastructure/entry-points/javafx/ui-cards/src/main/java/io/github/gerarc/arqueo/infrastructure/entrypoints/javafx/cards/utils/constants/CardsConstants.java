package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants;

public final class CardsConstants {

    public static final double HISTORY_GAP = 16;
    /** Under this width the history is one block per cut. */
    public static final double HISTORY_TABLE_WIDTH = 440;
    public static final double HISTORY_ROW_GAP = 8;
    /** The cuts a card panel lists: a year of them. */
    public static final int HISTORY_ROWS = 12;
    public static final double HISTORY_WINDOW_WIDTH = 620;
    public static final double HISTORY_WINDOW_HEIGHT = 640;

    private CardsConstants() {
    }

    public static final String CARDS_VIEW = "cards";
    public static final int CARDS_ORDER = 32;
    public static final String ABSENT = "—";
    public static final double CARD_MIN_WIDTH = 440.0;
    public static final int CARD_COLUMNS = 2;
    /** From this share of the limit on, the bar warns. */
    public static final double HIGH_USAGE = 0.7;
    public static final double GAP = 16.0;
    public static final double PANEL_SPACING = 12.0;
}
