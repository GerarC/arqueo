package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.RangeKind;

import java.util.List;

/** Constants of {@link FilterPanelController}. */
public final class FilterPanelControllerConstants {

    private FilterPanelControllerConstants() {
    }

    public static final double WIDTH = 356;

    public static final double MIN_WIDTH = 340;

    public static final double PICKER_WIDTH = 146;

    public static final List<RangeKind> SHORTCUTS = List.of(RangeKind.LAST_30_DAYS, RangeKind.THIS_MONTH,
            RangeKind.YEAR_TO_DATE, RangeKind.ALL);
}
