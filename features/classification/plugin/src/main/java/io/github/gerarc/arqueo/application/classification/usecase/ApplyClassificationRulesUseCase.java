package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.application.classification.utils.RuleMatcher;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.*;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationCandidate;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationOrigin;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRulesAppliedEvent;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import java.util.*;

/**
 * Materialises the classification the enabled rules give: the first enabled rule that matches a
 * movement decides it. Idempotent (only what changed is written) and it never touches a movement the user
 * classified by hand, because those movements are not offered as candidates.
 */
public final class ApplyClassificationRulesUseCase implements ApplyClassificationRulesServicePort {

    private final System.Logger log = System.getLogger(ApplyClassificationRulesUseCase.class.getName());

    private final ClassificationRuleQueryPort rules;
    private final MovementClassificationQueryPort queries;
    private final MovementClassificationCommandPort commands;
    private final ClockPort clock;

    private final EventPublisherPort events;

    public ApplyClassificationRulesUseCase(ClassificationRuleQueryPort rules, MovementClassificationQueryPort queries,
            MovementClassificationCommandPort commands, ClockPort clock) {
        this(rules, queries, commands, clock, EventPublisherPort.none());
    }

    /** @param events told when the rules changed something; a failure there never fails the call */
    public ApplyClassificationRulesUseCase(ClassificationRuleQueryPort rules, MovementClassificationQueryPort queries,
            MovementClassificationCommandPort commands, ClockPort clock, EventPublisherPort events) {
        this.events = Objects.requireNonNull(events, "events");
        this.rules = Objects.requireNonNull(rules, "rules");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public ApplyResult applyClassificationRules() {
        List<RuleMatcher> matchers = rules.findAll().stream()
                .filter(ClassificationRule::enabled)
                .map(RuleMatcher::new)
                .toList();
        Map<UUID, MovementClassification> existing = queries.findRuleClassifications();
        Map<UUID, MovementClassification> desired = new HashMap<>();
        if (!matchers.isEmpty()) {
            for (ClassificationCandidate candidate : queries.findRuleCandidates()) {
                Optional<ClassificationRule> rule = RuleMatcher.firstMatch(matchers, candidate);
                rule.ifPresent(found -> desired.put(candidate.movementId(), new MovementClassification(
                        candidate.movementId(), found.type(), found.categoryId(), ClassificationOrigin.RULE,
                        Optional.of(found.id()))));
            }
        }
        List<MovementClassification> upserts = new ArrayList<>();
        desired.forEach((movementId, classification) -> {
            if (!classification.equals(existing.get(movementId))) {
                upserts.add(classification);
            }
        });
        List<UUID> clears = existing.keySet().stream().filter(id -> !desired.containsKey(id)).toList();
        if (!upserts.isEmpty() || !clears.isEmpty()) {
            commands.applyRuleResults(upserts, clears, clock.now());
        }
        log.log(System.Logger.Level.INFO, "Classification rules applied: {0} matched, {1} written, {2} cleared",
                desired.size(), upserts.size(), clears.size());
        if (!upserts.isEmpty() || !clears.isEmpty()) {
            try {
                events.publish(new ClassificationRulesAppliedEvent(desired.size(), upserts.size(), clears.size()));
            } catch (RuntimeException e) {
                log.log(System.Logger.Level.WARNING, "An event listener failed", e);
            }
        }
        return new ApplyResult(desired.size(), upserts.size(), clears.size());
    }
}
