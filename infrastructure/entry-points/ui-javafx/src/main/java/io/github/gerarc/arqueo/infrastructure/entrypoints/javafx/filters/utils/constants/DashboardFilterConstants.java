package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants;

import java.time.LocalDate;

/** Constants of {@link DashboardFilter}. */
public final class DashboardFilterConstants {

    private DashboardFilterConstants() {
    }

    /** Stand-in for an open start in {@link #toDateRange()} (the domain range has no open ends). */
    public static final LocalDate EARLIEST = LocalDate.of(1900, 1, 1);

    /** Stand-in for an open end in {@link #toDateRange()}. */
    public static final LocalDate LATEST = LocalDate.of(9999, 12, 31);

    public static final String COP = "COP";
}
