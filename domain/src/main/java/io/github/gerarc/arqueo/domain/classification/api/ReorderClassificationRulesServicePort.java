package io.github.gerarc.arqueo.domain.classification.api;

import java.util.List;
import java.util.UUID;

/** Puts the rules in the given order (the rules not named follow in their current order) and applies the rules again. */
public interface ReorderClassificationRulesServicePort {

    void reorderClassificationRules(List<UUID> orderedRuleIds);
}
