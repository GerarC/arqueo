package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.FindPluginClassificationServicePort;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** What a plugin gave a movement, when there is something. */
public final class FindPluginClassificationUseCase implements FindPluginClassificationServicePort {

    private final MovementClassificationQueryPort queries;

    public FindPluginClassificationUseCase(MovementClassificationQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public Optional<MovementClassification> findPluginClassification(UUID movementId) {
        return queries.findPlugin(movementId);
    }
}
