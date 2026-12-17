package io.github.gerarc.arqueo.uikit.component.molecule.utils.constants;

import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import javafx.util.Duration;

/** Constants of {@link ToastHost}. */
public final class ToastHostConstants {

    private ToastHostConstants() {
    }

    public static final double MAX_WIDTH = 440;
    public static final double MARGIN = 16;
    public static final Duration LIFETIME = Duration.seconds(4);
    /** A warning or an error stays longer: it asks for a reaction and is harder to read at a glance. */
    public static final Duration WARNING_LIFETIME = Duration.seconds(7);
    public static final Duration ERROR_LIFETIME = Duration.seconds(10);
    public static final Duration FADE = Duration.millis(150);
    public static final int MAX_VISIBLE = 4;
    public static final String STYLE_CLASS = "uk-toast-host";
    public static final String DISMISSING_KEY = "uk-toast-dismissing";
}
