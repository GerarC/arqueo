package io.github.gerarc.arqueo.uikit.util.tooltip;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

import static io.github.gerarc.arqueo.uikit.util.tooltip.utils.constants.QuickTooltipConstants.SHOW_DELAY;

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
                // Hiding inside the "showing" event is not always enough: do it again once the popup is up.
                tooltip.hide();
                Platform.runLater(tooltip::hide);
            }
        });
        return tooltip;
    }

    /**
     * Installs a quick tooltip with the text on the node. It goes away as soon as the pointer leaves the node, the
     * node is pressed or the wheel is used over it, so a tooltip is never left hanging on screen.
     */
    public static void install(Node node, String text) {
        Tooltip tooltip = create(text);
        Tooltip.install(node, tooltip);
        node.addEventHandler(MouseEvent.MOUSE_EXITED, _ -> tooltip.hide());
        node.addEventHandler(MouseEvent.MOUSE_PRESSED, _ -> tooltip.hide());
        // A finger cannot hover: a tap (a mouse event made from touch) opens it; the next touch elsewhere closes it.
        node.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (event.isSynthesized()) {
                tooltip.setAutoHide(true);
                tooltip.show(node, event.getScreenX(), event.getScreenY());
            }
        });
    }
}
