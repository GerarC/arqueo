package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.application.classification.utils.validations.ClassificationValidations;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CreateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;
import java.util.UUID;

/** Creates a rule at the end of the order and applies the rules again. */
public final class CreateClassificationRuleUseCase implements CreateClassificationRuleServicePort {

    private final System.Logger log = System.getLogger(CreateClassificationRuleUseCase.class.getName());

    private final ClassificationRuleCommandPort commands;
    private final ClassificationRuleQueryPort queries;
    private final CategoryQueryPort categories;
    private final ApplyClassificationRulesServicePort apply;
    private final ClockPort clock;

    public CreateClassificationRuleUseCase(ClassificationRuleCommandPort commands, ClassificationRuleQueryPort queries,
            CategoryQueryPort categories, ApplyClassificationRulesServicePort apply, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public ClassificationRule createClassificationRule(ClassificationRuleDraft draft) {
        ClassificationRuleDraft valid = ClassificationValidations.rule(draft, categories);
        int priority = queries.findAll().stream().mapToInt(ClassificationRule::priority).max().orElse(0) + 1;
        ClassificationRule rule = new ClassificationRule(UUID.randomUUID(), priority, valid.enabled(), false,
                valid.matchMode(), valid.pattern(), valid.accountKind(), valid.institution(), valid.sign(),
                valid.type(), valid.categoryId(), valid.minAmount(), valid.maxAmount(), valid.dayOfMonth());
        commands.insert(rule, clock.now());
        log.log(System.Logger.Level.DEBUG, "Classification rule {0} created", rule.id());
        apply.applyClassificationRules();
        return rule;
    }
}
