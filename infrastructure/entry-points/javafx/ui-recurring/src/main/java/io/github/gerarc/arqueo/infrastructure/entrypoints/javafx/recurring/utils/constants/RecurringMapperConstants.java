package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants;

import java.util.List;

/** Constants of {@link RecurringMapper}. */
public final class RecurringMapperConstants {

    private RecurringMapperConstants() {
    }

    /** The horizons the user can choose, in days. */
    public static final List<Integer> HORIZONS = List.of(30, 60, 90, 180, 360);
}
