package io.github.gerarc.arqueo.uikit.component.atom;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.IconButtonConstants.ACTIVE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.IconButtonConstants.ICON_SIZE;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;

/**
 * A flat square button that shows only an icon. It can be marked {@code active} (the view or panel it stands for is the
 * one on screen), which changes its look.
 */
public final class IconButton extends Button {

    private final BooleanProperty active = new SimpleBooleanProperty(this, "active", false);

    /**
     * @param icon    the drawing
     * @param tooltip what the button does (also its accessible name)
     */
    public IconButton(Icon icon, String tooltip) {
        setGraphic(icon.node(ICON_SIZE));
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        getStyleClass().add("uk-icon-rail-button");
        setFocusTraversable(false);
        QuickTooltip.install(this, tooltip);
        setAccessibleText(tooltip);
        active.addListener((observable, previous, now) -> {
            if (now) {
                getStyleClass().add(ACTIVE_CLASS);
            } else {
                getStyleClass().remove(ACTIVE_CLASS);
            }
        });
    }

    public BooleanProperty activeProperty() {
        return active;
    }

    public void setActive(boolean value) {
        active.set(value);
    }
}
