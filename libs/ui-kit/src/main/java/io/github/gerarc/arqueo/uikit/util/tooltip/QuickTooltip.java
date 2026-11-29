package io.github.gerarc.arqueo.uikit.util.tooltip;

import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

/** Tooltips that appear almost at once and stay while the mouse is over the node (the default waits one second). */
public final class QuickTooltip {

    private static final Duration SHOW_DELAY = Duration.millis(50);

    private QuickTooltip() {
    }

    /** A tooltip with the quick timings. */
    public static Tooltip create(String text) {
        Tooltip tooltip = new Tooltip(text);
        tooltip.setShowDelay(SHOW_DELAY);
        tooltip.setHideDelay(Duration.ZERO);
        tooltip.setShowDuration(Duration.INDEFINITE);
        return tooltip;
    }

    /** Installs a quick tooltip with the text on the node. */
    public static void install(Node node, String text) {
        Tooltip.install(node, create(text));
    }
}
