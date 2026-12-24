package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.CheckMovementExistsServicePort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import java.util.Objects;
import java.util.UUID;

/** Whether there is a live movement with that id. */
public final class CheckMovementExistsUseCase implements CheckMovementExistsServicePort {

    private final MovementClassificationQueryPort queries;

    public CheckMovementExistsUseCase(MovementClassificationQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public boolean movementExists(UUID movementId) {
        return queries.movementExists(movementId);
    }
}
