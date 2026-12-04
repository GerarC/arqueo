package io.github.gerarc.arqueo.domain.classification.spi;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;

import java.time.Instant;
import java.util.List;

/** Stores the predefined categories and rules together, in one transaction. */
public interface DefaultClassificationCommandPort {

    void saveDefaults(List<Category> categories, List<ClassificationRule> rules, Instant at);
}
