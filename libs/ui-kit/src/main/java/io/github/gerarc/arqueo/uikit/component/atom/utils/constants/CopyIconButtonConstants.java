package io.github.gerarc.arqueo.uikit.component.atom.utils.constants;

import io.github.gerarc.arqueo.uikit.component.atom.CopyIconButton;
import javafx.util.Duration;

/** Constants of {@link CopyIconButton}. */
public final class CopyIconButtonConstants {

    private CopyIconButtonConstants() {
    }

    public static final double ICON_SIZE = 14;

    public static final String STYLE_CLASS = "uk-icon-button";

    /** How long the tick that confirms the copy stays on the button. */
    public static final Duration CONFIRMATION_TIME = Duration.millis(1200);
}
