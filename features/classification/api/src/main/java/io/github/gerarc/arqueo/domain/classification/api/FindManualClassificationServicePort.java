package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import java.util.Optional;
import java.util.UUID;

/** What the user gave a movement, when there is something. */
public interface FindManualClassificationServicePort {

    Optional<MovementClassification> findManualClassification(UUID movementId);
}
