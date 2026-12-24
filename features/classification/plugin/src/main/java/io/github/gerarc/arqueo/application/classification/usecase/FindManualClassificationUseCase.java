package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.FindManualClassificationServicePort;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** What the user gave a movement, when there is something. */
public final class FindManualClassificationUseCase implements FindManualClassificationServicePort {

    private final MovementClassificationQueryPort queries;

    public FindManualClassificationUseCase(MovementClassificationQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public Optional<MovementClassification> findManualClassification(UUID movementId) {
        return queries.findManual(movementId);
    }
}
