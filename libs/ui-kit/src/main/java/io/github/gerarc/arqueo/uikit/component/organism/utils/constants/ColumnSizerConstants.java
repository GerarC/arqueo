package io.github.gerarc.arqueo.uikit.component.organism.utils.constants;

import io.github.gerarc.arqueo.uikit.component.organism.utils.ColumnSizer;

/** Constants of {@link ColumnSizer}. */
public final class ColumnSizerConstants {

    private ColumnSizerConstants() {
    }

    /** How many times a table is measured again while it is not styled yet (its fonts are unknown until then). */
    public static final int MAX_FIT_ATTEMPTS = 5;
    /** Rows measured to decide a column width. */
    public static final int SAMPLE_ROWS = 60;
    /** Cell padding (8 on each side) plus a little room so the text never touches the ellipsis. */
    public static final double CELL_PADDING = 20;
    /** Room for the sort arrow next to a column title. */
    public static final double HEADER_EXTRA = 32;
    /** A column never needs to be wider than this by default... */
    public static final double MAX_PREF_WIDTH = 360;
    /** ...and long text (not figures) may shrink below its natural width down to this. */
    public static final double MAX_MIN_WIDTH = 110;
    /** Width kept free for a vertical scroll bar when the columns are fitted to the table. */
    public static final double SCROLLBAR_ROOM = 16;
    /** Bisection steps used to find the common width the widest columns are cut down to. */
    public static final int LEVEL_SEARCH_STEPS = 24;
    /** How long the width must stay still before the columns are measured again (milliseconds). */
    public static final int REFIT_DELAY_MS = 150;
}
