package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

/** The small purchases of one description. */
public record SmallSpendGroup(String description, int count, Money total) {
}
