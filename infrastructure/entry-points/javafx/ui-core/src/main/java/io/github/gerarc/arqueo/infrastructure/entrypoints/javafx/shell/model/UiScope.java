package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;

import java.util.Currency;
import java.util.Set;
import java.util.UUID;

/**
 * What the global filter and the selection ask the views to show.
 *
 * @param currency the currency of the filter, or null when there is none to choose
 * @param range    the date range
 * @param accounts the accounts the views are limited to (empty: every account)
 */
public record UiScope(Currency currency, DateRange range, Set<UUID> accounts) {
}
