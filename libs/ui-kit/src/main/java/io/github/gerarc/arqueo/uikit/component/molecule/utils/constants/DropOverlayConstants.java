package io.github.gerarc.arqueo.uikit.component.molecule.utils.constants;

import io.github.gerarc.arqueo.uikit.component.molecule.DropOverlay;
import javafx.css.PseudoClass;

/** Constants of {@link DropOverlay}. */
public final class DropOverlayConstants {

    private DropOverlayConstants() {
    }

    public static final String STYLE_CLASS = "uk-drop-overlay";
    public static final String MESSAGE_CLASS = "uk-drop-overlay-message";
    public static final String HINT_CLASS = "uk-drop-overlay-hint";
    public static final double ICON_SIZE = 40;
    /** Pseudo-class while the dragged files are of a kind the window does not accept. */
    public static final PseudoClass REJECT = PseudoClass.getPseudoClass("reject");
}
