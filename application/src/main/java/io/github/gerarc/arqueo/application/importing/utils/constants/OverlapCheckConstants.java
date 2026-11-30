package io.github.gerarc.arqueo.application.importing.utils.constants;

import io.github.gerarc.arqueo.application.importing.utils.OverlapCheck;

/** Constants of {@link OverlapCheck}. */
public final class OverlapCheckConstants {

    private OverlapCheckConstants() {
    }

    /** Code of the warning produced when two statements disagree on their shared days. */
    public static final String OVERLAP_MISMATCH = "OVERLAP_MISMATCH";
}
