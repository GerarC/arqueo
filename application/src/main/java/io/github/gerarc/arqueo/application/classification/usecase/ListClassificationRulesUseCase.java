package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.ListClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;

import java.util.List;
import java.util.Objects;

/** Lists the rules in the order they are tried. */
public final class ListClassificationRulesUseCase implements ListClassificationRulesServicePort {

    private final ClassificationRuleQueryPort rules;

    public ListClassificationRulesUseCase(ClassificationRuleQueryPort rules) {
        this.rules = Objects.requireNonNull(rules, "rules");
    }

    @Override
    public List<ClassificationRule> listClassificationRules() {
        return rules.findAll();
    }
}
