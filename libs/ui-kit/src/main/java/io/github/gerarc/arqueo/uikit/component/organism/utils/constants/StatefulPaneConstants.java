package io.github.gerarc.arqueo.uikit.component.organism.utils.constants;

import io.github.gerarc.arqueo.uikit.component.organism.StatefulPane;
import javafx.util.Duration;

/** Constants of {@link StatefulPane}. */
public final class StatefulPaneConstants {

    private StatefulPaneConstants() {
    }

    public static final int LOADING_LINES = 4;

    /** How long a new load waits before it replaces what is shown, so a load that ends at once flashes nothing. */
    public static final Duration LOADING_DELAY = Duration.millis(150);
}
