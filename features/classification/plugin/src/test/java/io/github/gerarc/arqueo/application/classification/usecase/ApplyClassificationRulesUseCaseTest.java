package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationCandidate;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationOrigin;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationSummary;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Applying the rules is first-match, idempotent and clears what no rule matches any more (in-memory fakes). */
class ApplyClassificationRulesUseCaseTest {

    private static final Instant NOW = Instant.parse("2031-03-01T10:00:00Z");

    private final List<ClassificationRule> rules = new ArrayList<>();
    private final List<ClassificationCandidate> candidates = new ArrayList<>();
    private final Map<UUID, MovementClassification> stored = new HashMap<>();
    private int writes;

    private final ClassificationRuleQueryPort ruleQueries = new ClassificationRuleQueryPort() {
        @Override
        public List<ClassificationRule> findAll() {
            return List.copyOf(rules);
        }

        @Override
        public Optional<ClassificationRule> find(UUID ruleId) {
            return rules.stream().filter(rule -> rule.id().equals(ruleId)).findFirst();
        }
    };

    private final MovementClassificationQueryPort queries = new MovementClassificationQueryPort() {
        @Override
        public List<ClassificationCandidate> findRuleCandidates() {
            return List.copyOf(candidates);
        }

        @Override
        public Map<UUID, MovementClassification> findRuleClassifications() {
            return Map.copyOf(stored);
        }

        @Override
        public boolean movementExists(UUID movementId) {
            return true;
        }

        @Override
        public Optional<MovementClassification> findManual(UUID movementId) {
            return Optional.empty();
        }

        @Override
        public Optional<MovementClassification> findPlugin(UUID movementId) {
            return Optional.empty();
        }

        @Override
        public List<UnclassifiedMovement> findUnclassified(DateRange range) {
            return List.of();
        }

        @Override
        public ClassificationSummary summarise() {
            throw new UnsupportedOperationException();
        }
    };

    private final MovementClassificationCommandPort commands = new MovementClassificationCommandPort() {
        @Override
        public void applyRuleResults(List<MovementClassification> upserts, Collection<UUID> clears, Instant at) {
            writes++;
            upserts.forEach(classification -> stored.put(classification.movementId(), classification));
            clears.forEach(stored::remove);
        }

        @Override
        public void saveManual(MovementClassification classification, Instant at) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clearManual(UUID movementId, Instant at) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void savePlugin(MovementClassification classification, Instant at) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clearPlugin(UUID movementId, Instant at) {
            throw new UnsupportedOperationException();
        }
    };

    private final ApplyClassificationRulesUseCase apply =
            new ApplyClassificationRulesUseCase(ruleQueries, queries, commands, () -> NOW,
                    io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort.none());

    private static ClassificationRule rule(String pattern, TransactionType type) {
        return new ClassificationRule(UUID.randomUUID(), 1, true, false, MatchMode.CONTAINS, pattern,
                Optional.empty(), Optional.empty(), RuleSign.ANY, Optional.of(type), Optional.empty());
    }

    private static ClassificationCandidate movement(String descriptionKey) {
        return new ClassificationCandidate(UUID.randomUUID(), AccountKind.SAVINGS, "synthetic-bank",
                new BigDecimal("-10"), descriptionKey, descriptionKey, LocalDate.of(2031, 2, 3));
    }

    @Test
    void theFirstMatchingRuleDecidesTheClassificationAndItIsMarkedAsComingFromARule() {
        ClassificationRule specific = rule("COFFEE", TransactionType.PURCHASE);
        ClassificationRule generic = rule("COF", TransactionType.COMMISSION);
        rules.addAll(List.of(specific, generic));
        ClassificationCandidate coffee = movement("COFFEESHOP");
        candidates.add(coffee);

        ApplyResult result = apply.applyClassificationRules();

        assertThat(result).isEqualTo(new ApplyResult(1, 1, 0));
        assertThat(stored.get(coffee.movementId())).satisfies(classification -> {
            assertThat(classification.type()).contains(TransactionType.PURCHASE);
            assertThat(classification.origin()).isEqualTo(ClassificationOrigin.RULE);
            assertThat(classification.ruleId()).contains(specific.id());
        });
    }

    @Test
    void applyingTwiceWritesNothingTheSecondTime() {
        rules.add(rule("COFFEE", TransactionType.PURCHASE));
        candidates.add(movement("COFFEESHOP"));

        apply.applyClassificationRules();
        ApplyResult second = apply.applyClassificationRules();

        assertThat(second).isEqualTo(new ApplyResult(1, 0, 0));
        assertThat(writes).isEqualTo(1);
    }

    @Test
    void aClassificationIsClearedWhenItsRuleNoLongerMatches() {
        rules.add(rule("COFFEE", TransactionType.PURCHASE));
        candidates.add(movement("COFFEESHOP"));
        apply.applyClassificationRules();

        rules.clear();
        ApplyResult result = apply.applyClassificationRules();

        assertThat(result).isEqualTo(new ApplyResult(0, 0, 1));
        assertThat(stored).isEmpty();
    }
}
