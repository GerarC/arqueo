package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

/** How many movements of a kind and the sum of their absolute amounts. */
public record KindVolume(FlowKind kind, int count, Money volume) {
}
