package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.application.classification.utils.validations.ClassificationValidations;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.UpdateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.exception.ClassificationRuleNotFoundException;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.model.UpdateClassificationRuleCommand;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;

/** Changes a rule (its priority and built-in flag are kept) and applies the rules again. */
public final class UpdateClassificationRuleUseCase implements UpdateClassificationRuleServicePort {

    private final ClassificationRuleCommandPort commands;
    private final ClassificationRuleQueryPort queries;
    private final CategoryQueryPort categories;
    private final ApplyClassificationRulesServicePort apply;
    private final ClockPort clock;

    public UpdateClassificationRuleUseCase(ClassificationRuleCommandPort commands, ClassificationRuleQueryPort queries,
            CategoryQueryPort categories, ApplyClassificationRulesServicePort apply, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public ClassificationRule updateClassificationRule(UpdateClassificationRuleCommand command) {
        ClassificationRule existing = queries.find(command.ruleId())
                .orElseThrow(() -> new ClassificationRuleNotFoundException(command.ruleId()));
        ClassificationRuleDraft valid = ClassificationValidations.rule(command.draft(), categories);
        ClassificationRule updated = new ClassificationRule(existing.id(), existing.priority(), valid.enabled(),
                existing.builtin(), valid.matchMode(), valid.pattern(), valid.accountKind(), valid.institution(),
                valid.sign(), valid.type(), valid.categoryId(), valid.minAmount(), valid.maxAmount(),
                valid.dayOfMonth());
        commands.update(updated, clock.now());
        apply.applyClassificationRules();
        return updated;
    }
}
