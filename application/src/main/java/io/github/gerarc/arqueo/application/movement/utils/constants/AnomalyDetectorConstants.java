package io.github.gerarc.arqueo.application.movement.utils.constants;

import io.github.gerarc.arqueo.application.movement.utils.AnomalyDetector;

/** Constants of {@link AnomalyDetector}. */
public final class AnomalyDetectorConstants {

    private AnomalyDetectorConstants() {
    }

    /** How many robust deviations above the median an amount must be (the usual 3.5 of the modified z-score). */
    public static final double ROBUST_LIMIT = 3.5;

    /** Makes the median absolute deviation comparable with a standard deviation of a normal sample. */
    public static final double MAD_SCALE = 1.4826;

    /** Makes the mean absolute deviation comparable with a standard deviation (used when the MAD is zero). */
    public static final double MEAN_DEVIATION_SCALE = 1.2533;

    /** Fewest movements a group needs to say what is usual. */
    public static final int MIN_SAMPLES = 4;
}
