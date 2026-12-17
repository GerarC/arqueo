package io.github.gerarc.arqueo.uikit.component.organism.utils.constants;

import io.github.gerarc.arqueo.uikit.component.organism.CalendarHeatMap;

/** Constants of {@link CalendarHeatMap}. */
public final class CalendarHeatMapConstants {

    private CalendarHeatMapConstants() {
    }

    /** How many steps the colour scale has, from 0 (nothing) to the last one (the most). */
    public static final int LEVELS = 5;

    public static final double CELL = 13;

    /** The biggest a square grows to when the map is fitted to a wide window. */
    public static final double MAX_CELL = 26;

    public static final int DAYS_IN_WEEK = 7;

    public static final int MONTH_LABEL_SPAN = 4;

    /** The first column holds the weekday names; the weeks start at the second. */
    public static final int FIRST_WEEK_COLUMN = 1;
}
