package io.github.gerarc.arqueo.uikit.component.organism.utils.constants;

import io.github.gerarc.arqueo.uikit.component.organism.utils.ColumnSizer;

/** Constants of {@link ColumnSizer}. */
public final class ColumnSizerConstants {

    public static final double PRIMARY_MIN_WIDTH = 240;

    private ColumnSizerConstants() {
    }

    /** How many times a table is measured again while it is not styled yet (its fonts are unknown until then). */
    public static final int MAX_FIT_ATTEMPTS = 5;

    /** Property of a column the sizer sets when some of its rows are longer than the column, so its cells wrap. */
    public static final String WRAP_KEY = "uk.wrap";
    /** Rows measured to decide a column width, spread over the whole list. */
    public static final int SAMPLE_ROWS = 200;
    /** The share of the rows that a text column is sized to fit; the longer ones wrap. */
    public static final double TARGET_PERCENTILE = 0.9;
    /** Text whose longest row is no wider than this is never cut or wrapped, like a figure. */
    public static final double SHORT_TEXT_WIDTH = 150;
    /** A text column is never forced wider than this to keep a long word whole (the cell ends in an ellipsis). */
    public static final double MAX_WORD_WIDTH = 160;
    /** Property set while the sizer itself changes the width of a column, to tell it from a drag by the user. */
    public static final String SIZING_KEY = "uk.sizing";
    /** Property of a column the user resized by hand: the sizer leaves it as it is. */
    public static final String MANUAL_KEY = "uk.manual";
    /** Property that tells the sizer already watches a column for manual resizing. */
    public static final String WATCHED_KEY = "uk.watched";
    /** Cell padding (8 on each side) plus a little room so the text never touches the ellipsis. */
    public static final double CELL_PADDING = 20;
    /** Room for the sort arrow next to a column title. */
    public static final double HEADER_EXTRA = 32;
    /** A column never needs to be wider than this by default... */
    public static final double MAX_PREF_WIDTH = 360;
    /** The narrowest a column title may be cut to. */
    public static final double MAX_MIN_WIDTH = 110;
    /** Width kept free for a vertical scroll bar when the columns are fitted to the table. */
    public static final double SCROLLBAR_ROOM = 16;
    /** How long the width must stay still before the columns are measured again (milliseconds). */
    public static final int REFIT_DELAY_MS = 150;
    public static final double PRIMARY_MAX_SHARE = 0.3;
}
