package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.time.LocalDate;

/** Constants of {@link ListUnclassifiedMovementsPresenter}. */
public final class ListUnclassifiedMovementsPresenterConstants {

    private ListUnclassifiedMovementsPresenterConstants() {
    }

    public static final DateRange EVERYTHING = new DateRange(LocalDate.of(1900, 1, 1), LocalDate.of(2999, 12, 31));
}
