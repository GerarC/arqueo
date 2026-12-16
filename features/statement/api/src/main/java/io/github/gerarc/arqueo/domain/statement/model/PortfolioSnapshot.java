package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.time.LocalDate;
import java.util.*;

/**
 * The positions held at a date, as a brokerage prints them: summary figures and positions, with no movements and
 * no opening balance. Its period is the calendar month of the date, up to that date.
 *
 * @param fileSha256     SHA-256 of the source file
 * @param account        the brokerage cash account
 * @param period         first day of the month of {@code asOf} up to {@code asOf}
 * @param asOf           the date the positions are held at
 * @param figures        the summary figures; all of them are required
 * @param positions      the positions, in document order
 * @param reconciliation outcome of the checks
 */
public record PortfolioSnapshot(
        String fileSha256,
        Account account,
        StatementPeriod period,
        LocalDate asOf,
        Map<PortfolioFigure, SourcedMoney> figures,
        List<PortfolioPosition> positions,
        ReconciliationStatus reconciliation) implements Statement {

    public PortfolioSnapshot {
        Objects.requireNonNull(fileSha256, "fileSha256");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(period, "period");
        Objects.requireNonNull(asOf, "asOf");
        Objects.requireNonNull(figures, "figures");
        Map<PortfolioFigure, SourcedMoney> copy = new EnumMap<>(PortfolioFigure.class);
        copy.putAll(figures);
        figures = Collections.unmodifiableMap(copy);
        positions = List.copyOf(positions);
        Objects.requireNonNull(reconciliation, "reconciliation");

        for (PortfolioFigure figure : PortfolioFigure.values()) {
            if (!figures.containsKey(figure)) {
                throw new IllegalArgumentException("a portfolio snapshot needs the figure " + figure);
            }
        }
        Currency currency = figures.get(PortfolioFigure.TOTAL_PORTFOLIO).money().currency();
        boolean mixed = figures.values().stream().anyMatch(f -> !f.money().currency().equals(currency))
                || positions.stream().anyMatch(p -> !p.value().currency().equals(currency)
                        || p.unitPrice().filter(price -> !price.currency().equals(currency)).isPresent()
                        || p.costPrice().filter(price -> !price.currency().equals(currency)).isPresent());
        if (mixed) {
            throw new IllegalArgumentException("a portfolio snapshot must use a single currency");
        }
        if (!asOf.equals(period.to()) || !period.from().equals(asOf.withDayOfMonth(1))) {
            throw new IllegalArgumentException("the period of a portfolio snapshot is its month up to the date");
        }
    }

    /** A snapshot has no movements. */
    @Override
    public List<Transaction> transactions() {
        return List.of();
    }

    /**
     * What the brokerage account itself holds: the total portfolio without the collective funds. Every fund has its
     * own account and statement, so counting it here as well would count it twice in the equity and the net worth.
     * The total portfolio stays in {@link #figures()}.
     */
    @Override
    public SourcedMoney closingBalance() {
        SourcedMoney total = figures.get(PortfolioFigure.TOTAL_PORTFOLIO);
        Money funds = figures.get(PortfolioFigure.COLLECTIVE_FUNDS).money();
        return new SourcedMoney(total.money().minus(funds), total.source());
    }

    @Override
    public Institution institution() {
        return account.institution();
    }
}
