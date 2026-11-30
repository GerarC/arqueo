package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.utils.constants;

import javafx.util.Duration;

/** Constants of {@link PrivacyController}. */
public final class PrivacyControllerConstants {

    private PrivacyControllerConstants() {
    }

    /** Style classes of the nodes that show figures or names. */
    public static final String[] SENSITIVE = {
            ".table-view", ".chart", ".arqueo-kpi-value", ".uk-amount", ".uk-heat-map", ".tree-view",
            ".arqueo-inspector-description"};

    public static final double BLUR_RADIUS = 14;

    public static final Duration SWEEP = Duration.millis(300);
}
