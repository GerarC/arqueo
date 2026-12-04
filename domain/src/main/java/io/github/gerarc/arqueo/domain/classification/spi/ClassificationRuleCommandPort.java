package io.github.gerarc.arqueo.domain.classification.spi;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Writes of classification rules. */
public interface ClassificationRuleCommandPort {

    /** Stores a new rule (version 1) with the priority it carries. */
    void insert(ClassificationRule rule, Instant at);

    /** Replaces the editable fields of the rule, version + 1; its priority and built-in flag are kept. */
    void update(ClassificationRule rule, Instant at);

    /** Soft-deletes the rule. */
    void delete(UUID ruleId, Instant at);

    /** Gives the rules the priorities 1, 2, 3... in the order of the list, in one transaction. */
    void reorder(List<UUID> orderedRuleIds, Instant at);
}
