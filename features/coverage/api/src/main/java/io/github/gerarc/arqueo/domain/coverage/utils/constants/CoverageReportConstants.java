package io.github.gerarc.arqueo.domain.coverage.utils.constants;

/** Constants of CoverageReport. */
public final class CoverageReportConstants {

    /** An account with nothing newer than this many days before the newest statement is taken as closed. */
    public static final int CLOSED_AFTER_DAYS = 92;
    /** An account is late when its statements end this many days or more before the newest one. */
    public static final int LATE_AFTER_DAYS = 10;

    private CoverageReportConstants() {
    }
}
