package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.Currency;
import java.util.List;

/**
 * A periodic statement issued by an institution. More kinds (funds, portfolio) are added to the
 * {@code permits} clause together with their parsers.
 */
public sealed interface Statement extends SourceDocument permits AccountStatement, CardStatement, FundStatement,
        PortfolioSnapshot {

    /** The account the statement belongs to. */
    Account account();

    StatementPeriod period();

    /** The movements, in document order. */
    List<Transaction> transactions();

    ReconciliationStatus reconciliation();

    /** The figures in the common vocabulary; a portfolio snapshot has none. */
    default List<Fact> facts() {
        return List.of();
    }

    /** Dates and rates of the statement; a portfolio snapshot has none. */
    default List<Term> terms() {
        return List.of();
    }

    /** The same statement with its dates and rates; kinds without them stay as they are. */
    default Statement withTerms(List<Term> found) {
        return this;
    }

    /** The balance at the end of the period, with the place it was read from. */
    SourcedMoney closingBalance();

    /**
     * The currency of the statement. A document with several currencies yields one statement per currency, and each
     * currency is a ledger of its own inside the account.
     */
    default Currency currency() {
        return closingBalance().money().currency();
    }
}
