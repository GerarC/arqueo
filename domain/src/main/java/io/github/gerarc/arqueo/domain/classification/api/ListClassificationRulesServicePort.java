package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;

import java.util.List;

/** Lists the rules in the order they are tried. */
public interface ListClassificationRulesServicePort {

    List<ClassificationRule> listClassificationRules();
}
