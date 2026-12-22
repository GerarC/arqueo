package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import io.github.gerarc.arqueo.domain.statement.model.Term;
import java.util.Optional;
import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Currency;
import java.util.List;

/** One section read: its summary, its rows and the exact debt derived from them. */
public record Parsed(Currency currency, BancolombiaCardSectionsSummary summary, List<BancolombiaCardRowsRow> rows, Money exactDebt,
        Optional<Term> dueDate) {
}
