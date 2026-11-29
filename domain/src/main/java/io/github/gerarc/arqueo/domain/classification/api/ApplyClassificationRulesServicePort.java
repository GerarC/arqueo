package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;

/** Classifies the movements with the enabled rules; idempotent and it never touches a classification set by hand. */
public interface ApplyClassificationRulesServicePort {

    ApplyResult applyClassificationRules();
}
