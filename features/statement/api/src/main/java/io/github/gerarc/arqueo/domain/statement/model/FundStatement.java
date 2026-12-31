package io.github.gerarc.arqueo.domain.statement.model;

import java.util.Optional;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.*;

/**
 * Statement of an investment fund: the investor holds units and the balance in pesos is the units times the unit
 * value. Deposits are positive and withdrawals (and the withholding paid by redeeming units) negative.
 *
 * @param fileSha256       SHA-256 of the source file
 * @param account          the investment account the statement belongs to
 * @param period           the days covered
 * @param openingBalance   printed balance at the start of the period
 * @param closingBalance   printed balance at the end of the period
 * @param openingUnits     units held at the start of the period
 * @param closingUnits     units held at the end of the period
 * @param unitValue        value of one unit in pesos at the end of the period, with the printed precision (a plain
 *                         decimal because {@code Money} does not keep more decimals than the currency has)
 * @param figures          the printed summary figures (every {@link FundFigure})
 * @param netReturnPercent net return of the period, in percent, when printed
 * @param annualFeePercent average monthly commission over the portfolio value, annualised, in percent, when printed
 * @param transactions     the movements, in document order
 * @param reconciliation   outcome of the checks (a returned statement is never {@code NOT_RECONCILED})
 */
public record FundStatement(
        String fileSha256,
        Account account,
        StatementPeriod period,
        SourcedMoney openingBalance,
        SourcedMoney closingBalance,
        SourcedDecimal openingUnits,
        SourcedDecimal closingUnits,
        SourcedDecimal unitValue,
        Map<FundFigure, SourcedMoney> figures,
        Optional<SourcedDecimal> netReturnPercent,
        Optional<SourcedDecimal> annualFeePercent,
        List<Transaction> transactions,
        ReconciliationStatus reconciliation,
        List<Fact> facts,
        List<Term> terms) implements Statement {

    public FundStatement(
            String fileSha256,
            Account account,
            StatementPeriod period,
            SourcedMoney openingBalance,
            SourcedMoney closingBalance,
            SourcedDecimal openingUnits,
            SourcedDecimal closingUnits,
            SourcedDecimal unitValue,
            Map<FundFigure, SourcedMoney> figures,
            Optional<SourcedDecimal> netReturnPercent,
            Optional<SourcedDecimal> annualFeePercent,
            List<Transaction> transactions,
            ReconciliationStatus reconciliation,
            List<Fact> facts) {
        this(fileSha256, account, period, openingBalance, closingBalance, openingUnits, closingUnits, unitValue, figures, netReturnPercent, annualFeePercent, transactions, reconciliation, facts, List.of());
    }

    /** The same statement with its dates and rates. */
    @Override
    public FundStatement withTerms(List<Term> found) {
        return new FundStatement(fileSha256, account, period, openingBalance, closingBalance, openingUnits, closingUnits, unitValue, figures, netReturnPercent, annualFeePercent, transactions, reconciliation, facts, found);
    }

    /** Without facts: statements not yet built by a parser (stored, imported by a plugin, synthetic). */
    public FundStatement(
            String fileSha256,
            Account account,
            StatementPeriod period,
            SourcedMoney openingBalance,
            SourcedMoney closingBalance,
            SourcedDecimal openingUnits,
            SourcedDecimal closingUnits,
            SourcedDecimal unitValue,
            Map<FundFigure, SourcedMoney> figures,
            Optional<SourcedDecimal> netReturnPercent,
            Optional<SourcedDecimal> annualFeePercent,
            List<Transaction> transactions,
            ReconciliationStatus reconciliation) {
        this(fileSha256, account, period, openingBalance, closingBalance, openingUnits, closingUnits, unitValue, figures, netReturnPercent, annualFeePercent, transactions, reconciliation, List.of());
    }

    public FundStatement {
        facts = Fact.ordered(facts);
        terms = Term.ordered(terms);
        Objects.requireNonNull(fileSha256, "fileSha256");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(period, "period");
        Objects.requireNonNull(openingBalance, "openingBalance");
        Objects.requireNonNull(closingBalance, "closingBalance");
        Objects.requireNonNull(openingUnits, "openingUnits");
        Objects.requireNonNull(closingUnits, "closingUnits");
        Objects.requireNonNull(unitValue, "unitValue");
        Objects.requireNonNull(figures, "figures");
        Objects.requireNonNull(netReturnPercent, "netReturnPercent");
        Objects.requireNonNull(annualFeePercent, "annualFeePercent");
        transactions = List.copyOf(transactions);
        Objects.requireNonNull(reconciliation, "reconciliation");

        Map<FundFigure, SourcedMoney> copy = new EnumMap<>(FundFigure.class);
        copy.putAll(figures);
        for (FundFigure figure : List.of(FundFigure.ADDITIONS, FundFigure.WITHDRAWALS)) {
            if (!copy.containsKey(figure)) {
                throw new IllegalArgumentException("a fund statement needs the figure " + figure);
            }
        }
        figures = Collections.unmodifiableMap(copy);

        Currency currency = closingBalance.money().currency();
        boolean mixed = !openingBalance.money().currency().equals(currency)
                || transactions.stream().anyMatch(t -> !t.amount().currency().equals(currency))
                || figures.values().stream().anyMatch(f -> !f.money().currency().equals(currency));
        if (mixed) {
            throw new IllegalArgumentException("a fund statement must use a single currency");
        }
        if (openingUnits.value().signum() < 0 || closingUnits.value().signum() < 0 || unitValue.value().signum() < 0) {
            throw new IllegalArgumentException("units and the unit value must not be negative");
        }
    }

    @Override
    public Institution institution() {
        return account.institution();
    }
}
