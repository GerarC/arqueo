package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ReorderClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.exception.ClassificationRuleNotFoundException;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Puts the rules in the given order (rules not named follow in their current order) and applies the rules again. */
public final class ReorderClassificationRulesUseCase implements ReorderClassificationRulesServicePort {

    private final ClassificationRuleCommandPort commands;
    private final ClassificationRuleQueryPort queries;
    private final ApplyClassificationRulesServicePort apply;
    private final ClockPort clock;

    public ReorderClassificationRulesUseCase(ClassificationRuleCommandPort commands,
            ClassificationRuleQueryPort queries, ApplyClassificationRulesServicePort apply, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void reorderClassificationRules(List<UUID> orderedRuleIds) {
        List<UUID> current = queries.findAll().stream().map(ClassificationRule::id).toList();
        Set<UUID> known = Set.copyOf(current);
        Set<UUID> order = new LinkedHashSet<>();
        for (UUID id : orderedRuleIds) {
            if (!known.contains(id)) {
                throw new ClassificationRuleNotFoundException(id);
            }
            order.add(id);
        }
        order.addAll(current);
        commands.reorder(List.copyOf(order), clock.now());
        apply.applyClassificationRules();
    }
}
