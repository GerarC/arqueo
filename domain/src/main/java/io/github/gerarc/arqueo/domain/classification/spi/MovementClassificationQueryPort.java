package io.github.gerarc.arqueo.domain.classification.spi;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationCandidate;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationSummary;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Pure reads of the classification of movements. */
public interface MovementClassificationQueryPort {

    /** The live movements the rules may classify: every one that has no manual or plugin classification. */
    List<ClassificationCandidate> findRuleCandidates();

    /** The classifications that come from a rule, by movement. */
    Map<UUID, MovementClassification> findRuleClassifications();

    boolean movementExists(UUID movementId);

    /** The classification the user (or a plugin acting for the user) gave to the movement, when there is one. */
    java.util.Optional<MovementClassification> findManual(UUID movementId);

    /** The classification a plugin gave to the movement, when there is one. */
    java.util.Optional<MovementClassification> findPlugin(UUID movementId);

    /** Live movements of the range with a live source whose effective type is unclassified, newest first. */
    List<UnclassifiedMovement> findUnclassified(DateRange range);

    /** Counts of the live movements with a live source per effective type and category. */
    ClassificationSummary summarise();
}
