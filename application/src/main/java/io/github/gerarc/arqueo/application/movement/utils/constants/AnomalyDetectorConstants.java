package io.github.gerarc.arqueo.application.movement.utils.constants;

import io.github.gerarc.arqueo.application.movement.utils.AnomalyDetector;

/** Constants of {@link AnomalyDetector}. */
public final class AnomalyDetectorConstants {

    private AnomalyDetectorConstants() {
    }

    /** How many standard deviations above the mean an amount must be. */
    public static final int SIGMAS = 2;

    /** Fewest movements a group needs to say what is usual. */
    public static final int MIN_SAMPLES = 3;
}
