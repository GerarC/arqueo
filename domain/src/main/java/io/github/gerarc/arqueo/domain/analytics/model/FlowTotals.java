package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

/** Income, expense (negative or zero) and their sum. */
public record FlowTotals(Money income, Money expense, Money net) {
}
