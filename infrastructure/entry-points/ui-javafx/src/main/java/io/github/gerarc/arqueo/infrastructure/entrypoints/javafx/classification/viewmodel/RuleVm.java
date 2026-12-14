package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;

import java.util.UUID;

/** One classification rule as the table shows it; the texts are already translated, the rule is kept for editing. */
public record RuleVm(
        UUID id,
        int priority,
        String patternText,
        String modeText,
        String signText,
        String typeText,
        String categoryText,
        String conditionsText,
        boolean enabled,
        ClassificationRule rule) {
}
