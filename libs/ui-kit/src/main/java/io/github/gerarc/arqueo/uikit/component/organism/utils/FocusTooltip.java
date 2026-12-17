package io.github.gerarc.arqueo.uikit.component.organism.utils;

import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;

/**
 * The tooltip of a chart element that is reached with the keyboard: it opens beside the element as if the pointer
 * were over it, so what the mouse shows on hover is also shown to someone using the arrow keys.
 */
public final class FocusTooltip {

    private final Tooltip tip = QuickTooltip.create("");

    /** Shows the text beside the anchor (nothing when quick tooltips are off or the anchor is not on screen). */
    public void show(Node anchor, String text) {
        Bounds bounds = anchor.getScene() == null ? null : anchor.localToScreen(anchor.getBoundsInLocal());
        if (bounds == null || !QuickTooltip.isEnabled() || text == null || text.isBlank()) {
            tip.hide();
            return;
        }
        tip.setText(text);
        tip.show(anchor, bounds.getMaxX() + 6, bounds.getMinY());
    }

    public void hide() {
        tip.hide();
    }
}
