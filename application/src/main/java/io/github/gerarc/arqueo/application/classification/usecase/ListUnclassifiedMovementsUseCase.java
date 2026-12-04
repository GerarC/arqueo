package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.ListUnclassifiedMovementsServicePort;
import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.util.List;
import java.util.Objects;

/** Lists the movements of a range whose effective type is still unclassified, newest first. */
public final class ListUnclassifiedMovementsUseCase implements ListUnclassifiedMovementsServicePort {

    private final MovementClassificationQueryPort queries;

    public ListUnclassifiedMovementsUseCase(MovementClassificationQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public List<UnclassifiedMovement> listUnclassifiedMovements(DateRange range) {
        return queries.findUnclassified(Objects.requireNonNull(range, "range"));
    }
}
