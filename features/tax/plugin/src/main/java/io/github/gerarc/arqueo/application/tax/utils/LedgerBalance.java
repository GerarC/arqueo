package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.UUID;

/**
 * The balance of one ledger (an account in one currency) at the end of a year, with the date it is really as of.
 * {@code exact} is false when no statement ends on that day.
 */
public record LedgerBalance(UUID accountId, Account account, Money balance, LocalDate asOf, boolean exact,
        boolean reconciled) {
}
