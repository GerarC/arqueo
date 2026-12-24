package io.github.gerarc.arqueo.application.classification.service;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;

/** Checks a rule draft before it is saved. */
public interface RuleDraftValidator {

    /** The draft cleaned (trimmed pattern, lower case institution, no empty filter), or an exception saying why not. */
    ClassificationRuleDraft validate(ClassificationRuleDraft draft);
}
