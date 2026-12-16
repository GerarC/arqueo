package io.github.gerarc.arqueo.domain.portfolio.utils;

import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;
import io.github.gerarc.arqueo.domain.portfolio.model.PortfolioHolding;
import io.github.gerarc.arqueo.domain.portfolio.model.PortfolioPoint;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioPosition;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static io.github.gerarc.arqueo.domain.portfolio.utils.constants.PortfolioCalculatorConstants.*;

/**
 * Builds the portfolio from the portfolio snapshots of the brokerage accounts. The positions are those of the newest
 * snapshot of each account; the currency is the one of the newest snapshot and snapshots in another currency are
 * left out. Pure: no clock, no storage.
 */
public final class PortfolioCalculator {

    private PortfolioCalculator() {
    }

    /** The portfolio of these snapshots; empty when there are none. */
    public static Optional<Portfolio> calculate(List<PortfolioSnapshot> snapshots) {
        Objects.requireNonNull(snapshots, "snapshots");
        Optional<PortfolioSnapshot> newest = snapshots.stream().max(Comparator.comparing(PortfolioSnapshot::asOf));
        if (newest.isEmpty()) {
            return Optional.empty();
        }
        Currency currency = newest.get().closingBalance().money().currency();
        List<PortfolioSnapshot> same = snapshots.stream()
                .filter(s -> s.closingBalance().money().currency().equals(currency)).toList();

        List<PortfolioPosition> held = latestPositions(same);
        BigDecimal total = sum(held, null);
        List<PortfolioHolding> holdings = held.stream().map(p -> holding(p, total, currency))
                .sorted(Comparator.comparing((PortfolioHolding h) -> KIND_ORDER.indexOf(h.kind()))
                        .thenComparing(h -> h.value().amount(), Comparator.reverseOrder())).toList();

        List<PortfolioHolding> withCost = holdings.stream()
                .filter(h -> h.kind() == PositionKind.EQUITY && h.cost().isPresent()).toList();
        BigDecimal gain = withCost.stream().map(h -> h.gain().orElseThrow().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cost = withCost.stream().map(h -> h.cost().orElseThrow().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Optional.of(new Portfolio(currency, newest.get().asOf(), holdings,
                new Money(sum(held, PositionKind.EQUITY), currency), new Money(sum(held, PositionKind.FUND), currency),
                new Money(sum(held, PositionKind.CASH_ACCOUNT), currency), new Money(total, currency),
                withCost.isEmpty() ? Optional.empty() : Optional.of(new Money(gain, currency)),
                percent(gain, cost), history(same)));
    }

    /** The positions of the newest snapshot of every account. */
    private static List<PortfolioPosition> latestPositions(List<PortfolioSnapshot> snapshots) {
        Map<UUID, PortfolioSnapshot> latest = new LinkedHashMap<>();
        for (PortfolioSnapshot snapshot : snapshots) {
            latest.merge(snapshot.account().id(), snapshot,
                    (a, b) -> b.asOf().isAfter(a.asOf()) ? b : a);
        }
        return latest.values().stream().flatMap(s -> s.positions().stream()).toList();
    }

    private static PortfolioHolding holding(PortfolioPosition position, BigDecimal total, Currency currency) {
        Optional<Money> cost = position.quantity().flatMap(quantity -> position.costPrice()
                .map(price -> new Money(quantity.multiply(price.amount()), currency)));
        Optional<Money> gain = cost.map(c -> position.value().minus(c));
        Optional<BigDecimal> gainPercent = cost.flatMap(c -> percent(gain.orElseThrow().amount(), c.amount()));
        BigDecimal share = total.signum() == 0 ? BigDecimal.ZERO
                : position.value().amount().multiply(HUNDRED).divide(total, PERCENT_SCALE, ROUNDING);
        return new PortfolioHolding(position.kind(), position.label(), position.quantity(), position.acquiredOn(),
                position.costPrice(), position.unitPrice(), position.value(), cost, gain, gainPercent, share);
    }

    /** A value over a base, in percent; empty when the base is zero. */
    private static Optional<BigDecimal> percent(BigDecimal value, BigDecimal base) {
        return base.signum() == 0 ? Optional.empty()
                : Optional.of(value.multiply(HUNDRED).divide(base, PERCENT_SCALE, ROUNDING));
    }

    /** One point per statement date; accounts that share a date are added. */
    private static List<PortfolioPoint> history(List<PortfolioSnapshot> snapshots) {
        Map<LocalDate, List<PortfolioPosition>> byDate = new TreeMap<>();
        for (PortfolioSnapshot snapshot : snapshots) {
            byDate.computeIfAbsent(snapshot.asOf(), d -> new ArrayList<>()).addAll(snapshot.positions());
        }
        List<PortfolioPoint> points = new ArrayList<>();
        byDate.forEach((date, positions) -> {
            BigDecimal equity = sum(positions, PositionKind.EQUITY);
            BigDecimal funds = sum(positions, PositionKind.FUND);
            BigDecimal cash = sum(positions, PositionKind.CASH_ACCOUNT);
            points.add(new PortfolioPoint(date, equity, funds, cash, equity.add(funds).add(cash)));
        });
        return points;
    }

    /** The value of the positions of a kind, or of all of them when the kind is null. */
    private static BigDecimal sum(List<PortfolioPosition> positions, PositionKind kind) {
        return positions.stream().filter(p -> kind == null || p.kind() == kind)
                .map(p -> p.value().amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
