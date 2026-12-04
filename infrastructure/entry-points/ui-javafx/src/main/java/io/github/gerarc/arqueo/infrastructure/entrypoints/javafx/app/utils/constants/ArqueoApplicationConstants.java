package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants;

/** Constants of {@link ArqueoApplication}. */
public final class ArqueoApplicationConstants {

    private ArqueoApplicationConstants() {
    }

    public static final double WIDTH = 1100;

    public static final double HEIGHT = 720;

    public static final double MIN_WIDTH = 900;

    public static final double MIN_HEIGHT = 600;

    public static final long CHECK_TIMEOUT_SECONDS = 20;

    /** Time to let the data load and the layout settle before a developer screenshot. */
    public static final long SCREENSHOT_SETTLE_MILLIS = 2500;
}
