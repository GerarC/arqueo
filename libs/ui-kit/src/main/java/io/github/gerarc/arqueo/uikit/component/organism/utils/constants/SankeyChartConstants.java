package io.github.gerarc.arqueo.uikit.component.organism.utils.constants;

/** Constants of the Sankey chart. */
public final class SankeyChartConstants {

    private SankeyChartConstants() {
    }

    /** How many chart colours the theme defines. */
    public static final int COLORS = 8;

    public static final double NODE_WIDTH = 14;

    /** Space between two nodes of a column. */
    public static final double NODE_GAP = 8;

    /** Room reserved on each side for the labels of the first and the last column. */
    public static final double LABEL_MARGIN = 170;

    /** Gap between a node and its label. */
    public static final double LABEL_PADDING = 6;

    public static final double DEFAULT_HEIGHT = 420;

    /** Room above the nodes for the label of the middle column. */
    public static final double TOP_MARGIN = 26;

    /** A band thinner than this is still drawn this thick so it stays visible. */
    public static final double MIN_BAND = 1;
}
