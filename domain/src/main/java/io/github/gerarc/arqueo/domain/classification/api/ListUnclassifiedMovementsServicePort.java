package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.util.List;

/** Lists the movements of a range of days whose effective type is still unclassified, newest first. */
public interface ListUnclassifiedMovementsServicePort {

    List<UnclassifiedMovement> listUnclassifiedMovements(DateRange range);
}
