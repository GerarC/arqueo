package io.github.gerarc.arqueo.domain.classification.api;

import java.util.UUID;

/** Deletes a rule and applies the rules again. */
public interface DeleteClassificationRuleServicePort {

    void deleteClassificationRule(UUID ruleId);
}
