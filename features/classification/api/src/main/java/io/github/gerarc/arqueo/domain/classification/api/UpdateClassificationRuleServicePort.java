package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.UpdateClassificationRuleCommand;

/** Changes a rule and applies the rules again. */
public interface UpdateClassificationRuleServicePort {

    ClassificationRule updateClassificationRule(UpdateClassificationRuleCommand command);
}
