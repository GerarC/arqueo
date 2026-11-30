package io.github.gerarc.arqueo.domain.extraction.utils.constants;

import io.github.gerarc.arqueo.domain.extraction.utils.LineGrouper;

/** Constants of {@link LineGrouper}. */
public final class LineGrouperConstants {

    private LineGrouperConstants() {
    }

    /**
     * Tolerance used everywhere lines are numbered for a {@code SourceRef}: the line number of a figure is only
     * meaningful with the grouping that produced it.
     */
    public static final double DEFAULT_Y_TOLERANCE = 2.0;
}
