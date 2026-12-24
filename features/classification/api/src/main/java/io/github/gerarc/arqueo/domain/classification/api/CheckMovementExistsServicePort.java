package io.github.gerarc.arqueo.domain.classification.api;

import java.util.UUID;

/** Whether there is a live movement with that id. */
public interface CheckMovementExistsServicePort {

    boolean movementExists(UUID movementId);
}
