package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.List;
import java.util.Objects;

/**
 * Statement of a savings account: opening and closing balances and the movements in between.
 *
 * @param fileSha256     SHA-256 of the source file
 * @param account        the account the statement belongs to
 * @param period         the days covered
 * @param openingBalance balance at the start of the period
 * @param closingBalance balance at the end of the period
 * @param transactions   the movements, in document order
 * @param summary        the figures of the summary box
 * @param reconciliation outcome of the checks (a returned statement is never {@code NOT_RECONCILED})
 */
public record AccountStatement(
        String fileSha256,
        Account account,
        StatementPeriod period,
        SourcedMoney openingBalance,
        SourcedMoney closingBalance,
        List<Transaction> transactions,
        AccountStatementSummary summary,
        ReconciliationStatus reconciliation,
        List<Fact> facts,
        List<Term> terms) implements Statement {

    public AccountStatement(
            String fileSha256,
            Account account,
            StatementPeriod period,
            SourcedMoney openingBalance,
            SourcedMoney closingBalance,
            List<Transaction> transactions,
            AccountStatementSummary summary,
            ReconciliationStatus reconciliation,
            List<Fact> facts) {
        this(fileSha256, account, period, openingBalance, closingBalance, transactions, summary, reconciliation, facts, List.of());
    }

    /** The same statement with its dates and rates. */
    @Override
    public AccountStatement withTerms(List<Term> found) {
        return new AccountStatement(fileSha256, account, period, openingBalance, closingBalance, transactions, summary, reconciliation, facts, found);
    }

    /** Without facts: statements not yet built by a parser (stored, imported by a plugin, synthetic). */
    public AccountStatement(
            String fileSha256,
            Account account,
            StatementPeriod period,
            SourcedMoney openingBalance,
            SourcedMoney closingBalance,
            List<Transaction> transactions,
            AccountStatementSummary summary,
            ReconciliationStatus reconciliation) {
        this(fileSha256, account, period, openingBalance, closingBalance, transactions, summary, reconciliation, List.of());
    }

    public AccountStatement {
        facts = Fact.ordered(facts);
        terms = Term.ordered(terms);
        Objects.requireNonNull(fileSha256, "fileSha256");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(period, "period");
        Objects.requireNonNull(openingBalance, "openingBalance");
        Objects.requireNonNull(closingBalance, "closingBalance");
        transactions = List.copyOf(transactions);
        Objects.requireNonNull(summary, "summary");
        Objects.requireNonNull(reconciliation, "reconciliation");
    }

    @Override
    public Institution institution() {
        return account.institution();
    }
}
