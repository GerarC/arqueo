package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;

/** Income and expense (negative or zero) of one day. */
public record DailyFlow(LocalDate date, Money income, Money expense) {
}
