package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;

import java.time.LocalDate;

/** One statement to generate; {@code openingShift} breaks the chain with the previous closing balance. */
public record Plan(Account account, String parserId, LocalDate from, LocalDate to, boolean withBalances,
        ReconciliationStatus reconciliation, long openingShift) {
}
