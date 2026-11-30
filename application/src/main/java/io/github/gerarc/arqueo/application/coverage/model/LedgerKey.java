package io.github.gerarc.arqueo.application.coverage.model;

import java.util.Currency;
import java.util.UUID;

/** One ledger: an account and one of its currencies. */
public record LedgerKey(UUID accountId, Currency currency) {
}
