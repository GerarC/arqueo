package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.DeleteClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.exception.ClassificationRuleNotFoundException;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;
import java.util.UUID;

/** Deletes a rule (also a predefined one) and applies the rules again. */
public final class DeleteClassificationRuleUseCase implements DeleteClassificationRuleServicePort {

    private final ClassificationRuleCommandPort commands;
    private final ClassificationRuleQueryPort queries;
    private final ApplyClassificationRulesServicePort apply;
    private final ClockPort clock;

    public DeleteClassificationRuleUseCase(ClassificationRuleCommandPort commands, ClassificationRuleQueryPort queries,
            ApplyClassificationRulesServicePort apply, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void deleteClassificationRule(UUID ruleId) {
        if (queries.find(ruleId).isEmpty()) {
            throw new ClassificationRuleNotFoundException(ruleId);
        }
        commands.delete(ruleId, clock.now());
        apply.applyClassificationRules();
    }
}
