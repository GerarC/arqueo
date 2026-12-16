package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;

/** Creates a rule at the end of the order and applies the rules again. */
public interface CreateClassificationRuleServicePort {

    ClassificationRule createClassificationRule(ClassificationRuleDraft draft);
}
