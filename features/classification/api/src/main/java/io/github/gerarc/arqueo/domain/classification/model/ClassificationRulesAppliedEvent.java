package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;

/** The rules were applied and classified or unclassified some movements. */
public record ClassificationRulesAppliedEvent(int matched, int written, int cleared) implements DomainEvent {
}
