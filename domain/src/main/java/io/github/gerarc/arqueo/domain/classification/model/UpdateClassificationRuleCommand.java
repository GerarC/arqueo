package io.github.gerarc.arqueo.domain.classification.model;

import java.util.Objects;
import java.util.UUID;

/** Request to change a rule; its priority and built-in flag are kept. */
public record UpdateClassificationRuleCommand(UUID ruleId, ClassificationRuleDraft draft) {

    public UpdateClassificationRuleCommand {
        Objects.requireNonNull(ruleId, "ruleId");
        Objects.requireNonNull(draft, "draft");
    }
}
