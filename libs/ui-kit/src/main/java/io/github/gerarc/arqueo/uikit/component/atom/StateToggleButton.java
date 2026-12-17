package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.beans.property.BooleanProperty;
import javafx.scene.control.ToggleButton;

/**
 * A toggle button kept in step with a boolean property of the application (privacy mode on or off): pressing it flips
 * the property and changing the property presses or releases it. The tooltip is optional.
 */
public final class StateToggleButton extends ToggleButton {

    public StateToggleButton(String text, String tooltip, BooleanProperty state) {
        super(text);
        selectedProperty().bindBidirectional(state);
        if (tooltip != null && !tooltip.isBlank()) {
            QuickTooltip.install(this, tooltip);
        }
    }
}
