package io.github.gerarc.arqueo.pluginapi.domain.account.model;

import java.time.LocalDate;

/**
 * A range of days.
 *
 * @param from first day, inclusive
 * @param to   last day, inclusive
 */
public record PeriodInfo(LocalDate from, LocalDate to) {
}
