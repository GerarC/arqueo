package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;

import java.util.List;

/**
 * A calendar year that has stored statements, with the accounts that have one touching it.
 *
 * @param year     the calendar year
 * @param accounts accounts with at least one statement whose period touches the year, in a stable order
 */
public record YearEntry(int year, List<AccountSummary> accounts) {

    public YearEntry {
        accounts = List.copyOf(accounts);
    }
}
