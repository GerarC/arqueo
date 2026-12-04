package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.YearMonth;

/** Running sum of all movements of an account up to the end of a month. */
public record PositionPoint(YearMonth month, Money cumulativeNet) {
}
