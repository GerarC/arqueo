package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.*;

/**
 * Statement of a credit card, seen from the user's side: purchases, fees and interest are negative,
 * payments and refunds positive, and the balance is minus the debt.
 *
 * @param fileSha256     SHA-256 of the source file
 * @param account        the card account the statement belongs to
 * @param period         the days covered
 * @param closingBalance balance at the end of the period (minus the total debt)
 * @param transactions   the movements, in document order
 * @param figures        the summary figures the document prints, with their printed sign
 * @param reconciliation outcome of the checks (a returned statement is never {@code NOT_RECONCILED})
 */
public record CardStatement(
        String fileSha256,
        Account account,
        StatementPeriod period,
        SourcedMoney closingBalance,
        List<Transaction> transactions,
        Map<CardFigure, SourcedMoney> figures,
        ReconciliationStatus reconciliation,
        List<Fact> facts,
        List<Term> terms) implements Statement {

    public CardStatement(
            String fileSha256,
            Account account,
            StatementPeriod period,
            SourcedMoney closingBalance,
            List<Transaction> transactions,
            Map<CardFigure, SourcedMoney> figures,
            ReconciliationStatus reconciliation,
            List<Fact> facts) {
        this(fileSha256, account, period, closingBalance, transactions, figures, reconciliation, facts, List.of());
    }

    /** The same statement with its dates and rates. */
    @Override
    public CardStatement withTerms(List<Term> found) {
        return new CardStatement(fileSha256, account, period, closingBalance, transactions, figures, reconciliation, facts, found);
    }

    /** Without facts: statements not yet built by a parser (stored, imported by a plugin, synthetic). */
    public CardStatement(
            String fileSha256,
            Account account,
            StatementPeriod period,
            SourcedMoney closingBalance,
            List<Transaction> transactions,
            Map<CardFigure, SourcedMoney> figures,
            ReconciliationStatus reconciliation) {
        this(fileSha256, account, period, closingBalance, transactions, figures, reconciliation, List.of());
    }

    public CardStatement {
        facts = Fact.ordered(facts);
        terms = Term.ordered(terms);
        Objects.requireNonNull(fileSha256, "fileSha256");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(period, "period");
        Objects.requireNonNull(closingBalance, "closingBalance");
        transactions = List.copyOf(transactions);
        Objects.requireNonNull(figures, "figures");
        Map<CardFigure, SourcedMoney> copy = new EnumMap<>(CardFigure.class);
        copy.putAll(figures);
        figures = Collections.unmodifiableMap(copy);
        Objects.requireNonNull(reconciliation, "reconciliation");

        Currency currency = closingBalance.money().currency();
        boolean mixed = transactions.stream().anyMatch(t -> !t.amount().currency().equals(currency))
                || figures.values().stream().anyMatch(f -> !f.money().currency().equals(currency));
        if (mixed) {
            throw new IllegalArgumentException("a card statement must use a single currency");
        }
    }

    /**
     * The balance at the start of the period: the printed previous balance (negated, because it is a debt) when
     * the document has one, otherwise the closing balance minus the movements, carrying the closing figure's
     * source.
     */
    public SourcedMoney openingBalance() {
        SourcedMoney previous = figures.get(CardFigure.PREVIOUS_BALANCE);
        if (previous != null) {
            return new SourcedMoney(previous.money().negate(), previous.source());
        }
        Money opening = closingBalance.money();
        for (Transaction transaction : transactions) {
            opening = opening.minus(transaction.amount());
        }
        return new SourcedMoney(opening, closingBalance.source());
    }

    @Override
    public Institution institution() {
        return account.institution();
    }
}
