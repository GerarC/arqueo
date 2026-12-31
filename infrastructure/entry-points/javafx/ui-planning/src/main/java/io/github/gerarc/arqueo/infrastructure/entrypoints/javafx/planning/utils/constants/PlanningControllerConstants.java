package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants;

/** Constants of the Planning view and its tabs. */
public final class PlanningControllerConstants {

    /** The narrowest the flow diagram is drawn. */
    public static final double FLOW_MIN_WIDTH = 640;

    private PlanningControllerConstants() {
    }

    public static final double GAP = 16;

    public static final double TILE_MIN_WIDTH = 250;

    public static final double TOOLBAR_PADDING = 12;
    /** Narrower than this the flow is told as two lists: the diagram would show only a slice of itself. */
    public static final double FLOW_LIST_BELOW_WIDTH = 560;
}
