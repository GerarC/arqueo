package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.IconButtonConstants.ACTIVE;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.IconButtonConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.IconButtonConstants.STYLE_CLASS;

/**
 * A flat square button that shows only an icon. It can be marked {@code active} (the view or panel it stands for is the
 * one on screen), which sets the {@code :uk-active} pseudo-class. It takes keyboard focus like any button, and its
 * tooltip text is also its accessible name.
 */
public sealed class IconButton extends Button permits CopyIconButton {

    private final BooleanProperty active = new SimpleBooleanProperty(this, "active", false);
    private final double iconSize;

    /**
     * @param icon    the drawing
     * @param tooltip what the button does (also its accessible name)
     */
    public IconButton(Icon icon, String tooltip) {
        this(icon, tooltip, STYLE_CLASS, ICON_SIZE);
    }

    /** The same button with a smaller or larger drawing (inside a chip, a banner or a text field). */
    public IconButton(Icon icon, String tooltip, double iconSize) {
        this(icon, tooltip, STYLE_CLASS, iconSize);
    }

    /** For the kit's own variants: another style class and icon size. */
    IconButton(Icon icon, String tooltip, String styleClass, double iconSize) {
        this.iconSize = iconSize;
        setIcon(icon);
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        getStyleClass().add(styleClass);
        QuickTooltip.install(this, tooltip);
        setAccessibleText(tooltip);
        active.addListener((observable, previous, now) -> pseudoClassStateChanged(ACTIVE, now));
    }

    /** Changes the drawing, keeping the size. */
    public final void setIcon(Icon icon) {
        setGraphic(icon.node(iconSize));
    }

    public final BooleanProperty activeProperty() {
        return active;
    }

    public final boolean isActive() {
        return active.get();
    }

    public final void setActive(boolean value) {
        active.set(value);
    }
}
