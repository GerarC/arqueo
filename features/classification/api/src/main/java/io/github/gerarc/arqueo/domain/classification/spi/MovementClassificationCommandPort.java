package io.github.gerarc.arqueo.domain.classification.spi;

import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Writes of the classification of movements. */
public interface MovementClassificationCommandPort {

    /**
     * Stores the results of applying the rules in one transaction: the given rule classifications are written (a
     * manual one is never overwritten) and the rule classifications of the movements to clear are removed.
     */
    void applyRuleResults(List<MovementClassification> upserts, Collection<UUID> clears, Instant at);

    /** Stores the classification the user gave to a movement, replacing any other. */
    void saveManual(MovementClassification classification, Instant at);

    /** Removes the classification the user gave to a movement. */
    void clearManual(UUID movementId, Instant at);

    /**
     * Stores the classification a plugin gave to a movement, replacing a rule one; one the user set by hand is kept.
     */
    void savePlugin(MovementClassification classification, Instant at);

    /** Removes the classification a plugin gave to a movement. */
    void clearPlugin(UUID movementId, Instant at);
}
