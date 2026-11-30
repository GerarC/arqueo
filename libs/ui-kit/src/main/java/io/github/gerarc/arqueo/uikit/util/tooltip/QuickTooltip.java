package io.github.gerarc.arqueo.uikit.util.tooltip;

import static io.github.gerarc.arqueo.uikit.util.tooltip.utils.constants.QuickTooltipConstants.SHOW_DELAY;

import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

/**
 * Tooltips that appear almost at once and stay while the mouse is over the node (the default waits one second).
 * They can be switched off all together (privacy mode hides the values they would show).
 */
public final class QuickTooltip {
    private static volatile boolean enabled = true;

    private QuickTooltip() {
    }

    /** Whether quick tooltips are shown; false makes every one of them hide itself as soon as it opens. */
    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /** A tooltip with the quick timings. */
    public static Tooltip create(String text) {
        Tooltip tooltip = new Tooltip(text);
        tooltip.setShowDelay(SHOW_DELAY);
        tooltip.setHideDelay(Duration.ZERO);
        tooltip.setShowDuration(Duration.INDEFINITE);
        tooltip.setOnShowing(_ -> {
            if (!enabled) {
                tooltip.hide();
            }
        });
        return tooltip;
    }

    /** Installs a quick tooltip with the text on the node. */
    public static void install(Node node, String text) {
        Tooltip.install(node, create(text));
    }
}
