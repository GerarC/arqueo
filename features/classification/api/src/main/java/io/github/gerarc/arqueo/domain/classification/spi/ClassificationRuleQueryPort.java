package io.github.gerarc.arqueo.domain.classification.spi;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Pure reads of classification rules. */
public interface ClassificationRuleQueryPort {

    /** The live rules, lowest priority number first. */
    List<ClassificationRule> findAll();

    Optional<ClassificationRule> find(UUID ruleId);
}
