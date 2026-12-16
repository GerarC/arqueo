package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants;

/** Constants of the flow mapper: columns and chart colours (0-based indexes into the theme's chart colours). */
public final class FlowMapperConstants {

    private FlowMapperConstants() {
    }

    public static final int LEFT = 0;
    public static final int MIDDLE = 1;
    public static final int RIGHT = 2;

    public static final int INCOME_COLOR = 1;
    public static final int SAVING_COLOR = 1;
    public static final int DEFICIT_COLOR = 3;
    public static final int TOTAL_COLOR = 7;
    public static final int OTHER_COLOR = 6;

    /** Spending categories take these colours in turn (the deficit colour is kept for the deficit). */
    public static final int[] SPENDING_COLORS = {0, 2, 4, 5};
}
