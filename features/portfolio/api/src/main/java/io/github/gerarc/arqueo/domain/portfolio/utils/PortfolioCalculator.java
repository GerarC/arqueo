package io.github.gerarc.arqueo.domain.portfolio.utils;

import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.portfolio.model.FundWindowReturn;
import io.github.gerarc.arqueo.domain.portfolio.model.FundRates;
import io.github.gerarc.arqueo.domain.portfolio.model.FundReturn;
import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;
import io.github.gerarc.arqueo.domain.portfolio.model.PortfolioHolding;
import io.github.gerarc.arqueo.domain.portfolio.model.PortfolioPoint;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioPosition;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static io.github.gerarc.arqueo.domain.portfolio.utils.constants.PortfolioCalculatorConstants.*;

/**
 * Builds the portfolio. Shares and cash come from the newest portfolio snapshot of each brokerage account. Funds come
 * from the newest statement of each investment account, whatever its institution, so a fund of a bank shows next to
 * the funds of the broker; a fund that the broker's snapshot lists without a statement of its own keeps only its
 * value. The currency is the one of the newest document and the rest is left out. Pure: no clock, no storage.
 */
public final class PortfolioCalculator {

    private PortfolioCalculator() {
    }

    /**
     * The portfolio of these snapshots and fund statements; empty when there are none.
     *
     * @param aliases the names the user gave the accounts, used for a fund the snapshot does not name
     */
    public static Optional<Portfolio> calculate(List<PortfolioSnapshot> snapshots, List<FundStatement> funds,
            Map<UUID, String> aliases) {
        Objects.requireNonNull(snapshots, "snapshots");
        Objects.requireNonNull(funds, "funds");
        Objects.requireNonNull(aliases, "aliases");
        Optional<Currency> chosen = currencyOfNewest(snapshots, funds);
        if (chosen.isEmpty()) {
            return Optional.empty();
        }
        Currency currency = chosen.get();
        List<PortfolioSnapshot> sameSnapshots = snapshots.stream()
                .filter(s -> s.closingBalance().money().currency().equals(currency)).toList();
        List<FundStatement> sameFunds = funds.stream()
                .filter(f -> f.closingBalance().money().currency().equals(currency)).toList();

        Collection<PortfolioSnapshot> newestSnapshots = newestByAccount(sameSnapshots, s -> s.account().id(),
                PortfolioSnapshot::asOf).values();
        List<FundStatement> newestFunds = newestByAccount(sameFunds, f -> f.account().id(),
                f -> f.period().to()).values().stream().filter(f -> f.closingBalance().money().signum() != 0).toList();

        List<PortfolioPosition> plain = new ArrayList<>();
        for (PortfolioSnapshot snapshot : newestSnapshots) {
            snapshot.positions().stream().filter(p -> p.kind() != PositionKind.FUND).forEach(plain::add);
            plain.addAll(fundsWithoutStatement(snapshot, sameFunds));
        }
        BigDecimal total = plain.stream().map(p -> p.value().amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        for (FundStatement fund : newestFunds) {
            total = total.add(fund.closingBalance().money().amount());
        }

        List<PortfolioHolding> holdings = new ArrayList<>();
        for (PortfolioPosition position : plain) {
            holdings.add(holding(position, total, currency));
        }
        for (FundStatement fund : newestFunds) {
            holdings.add(fundHolding(fund, name(fund, newestSnapshots, aliases), total, sameFunds));
        }
        holdings.sort(Comparator.comparing((PortfolioHolding h) -> KIND_ORDER.indexOf(h.kind()))
                .thenComparing(h -> h.value().amount(), Comparator.reverseOrder()));

        List<PortfolioHolding> withCost = holdings.stream()
                .filter(h -> h.kind() == PositionKind.EQUITY && h.cost().isPresent()).toList();
        BigDecimal gain = withCost.stream().map(h -> h.gain().orElseThrow().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cost = withCost.stream().map(h -> h.cost().orElseThrow().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LocalDate asOf = newestDate(sameSnapshots, sameFunds);
        return Optional.of(new Portfolio(currency, asOf, holdings, new Money(sum(holdings, PositionKind.EQUITY), currency),
                new Money(sum(holdings, PositionKind.FUND), currency),
                new Money(sum(holdings, PositionKind.CASH_ACCOUNT), currency), new Money(total, currency),
                withCost.isEmpty() ? Optional.empty() : Optional.of(new Money(gain, currency)),
                percent(gain, cost), history(sameSnapshots, sameFunds),
                newestFunds.stream().map(fund -> rates(fund, name(fund, newestSnapshots, aliases)))
                        .filter(found -> found.periodReturn().isPresent() || !found.windows().isEmpty())
                        .sorted(Comparator.comparing(FundRates::label))
                        .toList()));
    }

    // ---------------------------------------------------------------- holdings

    private static PortfolioHolding holding(PortfolioPosition position, BigDecimal total, Currency currency) {
        Optional<Money> cost = position.quantity().flatMap(quantity -> position.costPrice()
                .map(price -> new Money(quantity.multiply(price.amount()), currency)));
        Optional<Money> gain = cost.map(c -> position.value().minus(c));
        Optional<BigDecimal> gainPercent = cost.flatMap(c -> percent(gain.orElseThrow().amount(), c.amount()));
        return new PortfolioHolding(position.kind(), position.label(), position.quantity(), position.acquiredOn(),
                position.costPrice(), position.unitPrice().map(Money::amount), position.value(), cost, gain,
                gainPercent, share(position.value().amount(), total));
    }

    private static PortfolioHolding fundHolding(FundStatement fund, String label, BigDecimal total,
            List<FundStatement> all) {
        FundReturn r = FundReturns.of(fund, all);
        Money value = fund.closingBalance().money();
        return new PortfolioHolding(PositionKind.FUND, label, Optional.of(r.units()), Optional.empty(),
                Optional.empty(), Optional.of(r.unitValue()), value, Optional.of(r.capital()), Optional.of(r.gain()),
                r.gainPercent(), share(value.amount(), total));
    }

    private static BigDecimal share(BigDecimal value, BigDecimal total) {
        return total.signum() == 0 ? BigDecimal.ZERO
                : value.multiply(HUNDRED).divide(total, PERCENT_SCALE, ROUNDING);
    }

    /** A value over a base, in percent; empty when the base is zero. */
    static Optional<BigDecimal> percent(BigDecimal value, BigDecimal base) {
        return base.signum() == 0 ? Optional.empty()
                : Optional.of(value.multiply(HUNDRED).divide(base, PERCENT_SCALE, ROUNDING));
    }

    private static FundRates rates(FundStatement fund, String label) {
        return new FundRates(label, fund.period().from(), fund.period().to(),
                fund.netReturnPercent().map(SourcedDecimal::value),
                fund.terms().stream().filter(term -> term.kind() == TermKind.FUND_RETURN)
                        .map(term -> new FundWindowReturn(term.detail(), new BigDecimal(term.value())))
                        .toList());
    }

    /**
     * The name of a fund: the one the broker prints for it when a snapshot of the date lists a fund with the same
     * balance, else the name the user gave the account, else the institution and the last digits.
     */
    private static String name(FundStatement fund, Collection<PortfolioSnapshot> snapshots,
            Map<UUID, String> aliases) {
        for (PortfolioSnapshot snapshot : snapshots) {
            if (snapshot.asOf().equals(fund.period().to())) {
                Optional<PortfolioPosition> listed = snapshot.positions().stream()
                        .filter(p -> p.kind() == PositionKind.FUND && sameBalance(fund, p)).findFirst();
                if (listed.isPresent()) {
                    return listed.get().label();
                }
            }
        }
        return aliases.getOrDefault(fund.account().id(),
                fund.account().institution().code() + " ****" + fund.account().last4());
    }

    private static boolean sameBalance(FundStatement fund, PortfolioPosition position) {
        return fund.closingBalance().money().currency().equals(position.value().currency())
                && fund.closingBalance().money().amount().compareTo(position.value().amount()) == 0;
    }

    /** The fund positions of a snapshot that no fund statement ending on its date explains. */
    private static List<PortfolioPosition> fundsWithoutStatement(PortfolioSnapshot snapshot,
            List<FundStatement> funds) {
        List<FundStatement> sameDate = new ArrayList<>(
                funds.stream().filter(f -> f.period().to().equals(snapshot.asOf())).toList());
        List<PortfolioPosition> result = new ArrayList<>();
        for (PortfolioPosition position : snapshot.positions()) {
            if (position.kind() != PositionKind.FUND) {
                continue;
            }
            Optional<FundStatement> match = sameDate.stream().filter(f -> sameBalance(f, position)).findFirst();
            if (match.isPresent()) {
                sameDate.remove(match.get());
            } else {
                result.add(position);
            }
        }
        return result;
    }

    // ---------------------------------------------------------------- history

    /** One point per date of a statement; what has no statement at a date keeps the one before. */
    private static List<PortfolioPoint> history(List<PortfolioSnapshot> snapshots, List<FundStatement> funds) {
        SortedSet<LocalDate> dates = new TreeSet<>();
        snapshots.forEach(s -> dates.add(s.asOf()));
        funds.forEach(f -> dates.add(f.period().to()));
        List<PortfolioPoint> points = new ArrayList<>();
        for (LocalDate date : dates) {
            Collection<PortfolioSnapshot> held = newestByAccount(
                    snapshots.stream().filter(s -> !s.asOf().isAfter(date)).toList(), s -> s.account().id(),
                    PortfolioSnapshot::asOf).values();
            BigDecimal equity = BigDecimal.ZERO;
            BigDecimal cash = BigDecimal.ZERO;
            BigDecimal fundValue = BigDecimal.ZERO;
            for (PortfolioSnapshot snapshot : held) {
                equity = equity.add(sumPositions(snapshot.positions(), PositionKind.EQUITY));
                cash = cash.add(sumPositions(snapshot.positions(), PositionKind.CASH_ACCOUNT));
                fundValue = fundValue.add(sumPositions(fundsWithoutStatement(snapshot, funds), PositionKind.FUND));
            }
            for (FundStatement fund : newestByAccount(funds.stream().filter(f -> !f.period().to().isAfter(date))
                    .toList(), f -> f.account().id(), f -> f.period().to()).values()) {
                fundValue = fundValue.add(fund.closingBalance().money().amount());
            }
            points.add(new PortfolioPoint(date, equity, fundValue, cash, equity.add(fundValue).add(cash)));
        }
        return points;
    }

    // ---------------------------------------------------------------- helpers

    /** The newest document of each account, by the given date. */
    private static <T> Map<UUID, T> newestByAccount(List<T> documents, java.util.function.Function<T, UUID> account,
            java.util.function.Function<T, LocalDate> date) {
        Map<UUID, T> newest = new LinkedHashMap<>();
        for (T document : documents) {
            newest.merge(account.apply(document), document,
                    (a, b) -> date.apply(b).isAfter(date.apply(a)) ? b : a);
        }
        return newest;
    }

    /** The currency of the newest document; a snapshot wins a tie. */
    private static Optional<Currency> currencyOfNewest(List<PortfolioSnapshot> snapshots, List<FundStatement> funds) {
        Optional<PortfolioSnapshot> snapshot = snapshots.stream().max(Comparator.comparing(PortfolioSnapshot::asOf));
        Optional<FundStatement> fund = funds.stream().max(Comparator.comparing(f -> f.period().to()));
        if (snapshot.isPresent() && (fund.isEmpty() || !fund.get().period().to().isAfter(snapshot.get().asOf()))) {
            return Optional.of(snapshot.get().closingBalance().money().currency());
        }
        return fund.map(f -> f.closingBalance().money().currency());
    }

    private static LocalDate newestDate(List<PortfolioSnapshot> snapshots, List<FundStatement> funds) {
        LocalDate newest = LocalDate.MIN;
        for (PortfolioSnapshot snapshot : snapshots) {
            newest = newest.isBefore(snapshot.asOf()) ? snapshot.asOf() : newest;
        }
        for (FundStatement fund : funds) {
            newest = newest.isBefore(fund.period().to()) ? fund.period().to() : newest;
        }
        return newest;
    }

    private static BigDecimal sum(List<PortfolioHolding> holdings, PositionKind kind) {
        return holdings.stream().filter(h -> h.kind() == kind).map(h -> h.value().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal sumPositions(List<PortfolioPosition> positions, PositionKind kind) {
        return positions.stream().filter(p -> p.kind() == kind).map(p -> p.value().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
