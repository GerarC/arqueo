package io.github.gerarc.arqueo.uikit.component.atom.utils.constants;

import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import javafx.css.PseudoClass;

/** Constants of {@link IconButton}. */
public final class IconButtonConstants {

    private IconButtonConstants() {
    }

    public static final double ICON_SIZE = 20;

    public static final String STYLE_CLASS = "uk-icon-rail-button";

    /** Pseudo-class of a button whose view or panel is the one on screen ({@code :uk-active} in the stylesheet). */
    public static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("uk-active");
}
