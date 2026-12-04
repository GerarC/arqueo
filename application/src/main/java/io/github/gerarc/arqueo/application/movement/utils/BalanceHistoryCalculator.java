package io.github.gerarc.arqueo.application.movement.utils;

import static io.github.gerarc.arqueo.application.movement.utils.constants.BalanceHistoryCalculatorConstants.STATEMENT_ORDER;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import io.github.gerarc.arqueo.domain.movement.model.BalancePoint;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Rebuilds the balance of one ledger (an account in one currency) day by day from its statements. Pure, and it does not care what
 * kind of account it is.
 *
 * <p>For each statement, in order of period start then file hash, the points are: the opening balance at
 * the first day, then the running balance after every line (the balance the statement prints when it
 * prints one, otherwise the previous balance plus the amount), keeping the last value of each day, and
 * the closing balance at the last day. Where statements overlap, the earlier statement wins for every day
 * it covers. The result is cut to the requested range; when a statement covers the first day of the
 * range, the balance carried in from before it is given as a point on that day.
 */
public final class BalanceHistoryCalculator {

    private BalanceHistoryCalculator() {
    }

    /**
     * @param accountId the account
     * @param currency  the ledger: only the statements of the account in this currency count
     * @param range     inclusive days to return
     * @param overviews statements of any account; those of other accounts are ignored
     * @param lines     lines of the statements that overlap the range (those of other statements are ignored)
     */
    public static BalanceHistory calculate(
            UUID accountId, Currency currency, DateRange range, List<StatementOverview> overviews,
            List<StatementLine> lines) {
        List<StatementOverview> statements = overviews.stream()
                .filter(s -> s.accountId().equals(accountId))
                .filter(s -> s.currency().equals(currency))
                .filter(s -> overlaps(s.period(), range))
                .sorted(STATEMENT_ORDER)
                .toList();
        Map<UUID, List<StatementLine>> linesByStatement = lines.stream()
                .collect(Collectors.groupingBy(StatementLine::statementId));

        TreeMap<LocalDate, BalancePoint> merged = new TreeMap<>();
        List<StatementPeriod> earlier = new ArrayList<>();
        for (StatementOverview statement : statements) {
            List<StatementLine> own = inBalanceOrder(
                    linesByStatement.getOrDefault(statement.statementId(), List.of()));
            for (BalancePoint point : pointsOf(statement, own).values()) {
                if (earlier.stream().noneMatch(period -> period.contains(point.date()))) {
                    merged.put(point.date(), point);
                }
            }
            earlier.add(statement.period());
        }

        boolean rangeStartCovered = statements.stream().anyMatch(s -> s.period().contains(range.from()));
        if (rangeStartCovered && !merged.containsKey(range.from()) && merged.lowerEntry(range.from()) != null) {
            BalancePoint before = merged.lowerEntry(range.from()).getValue();
            merged.put(range.from(), new BalancePoint(range.from(), before.balance(), before.source()));
        }
        List<BalancePoint> points = merged.values().stream()
                .filter(point -> range.contains(point.date()))
                .toList();
        return new BalanceHistory(accountId, currency, points);
    }

    /**
     * The lines in the order the balance moves. A statement that prints the balance of each row is read in print
     * order. One that does not (a card) lists rows out of date order, so its running balance is built day by day:
     * by date, then by position.
     */
    private static List<StatementLine> inBalanceOrder(List<StatementLine> lines) {
        boolean printed = !lines.isEmpty() && lines.stream().allMatch(line -> line.balanceAfter().isPresent());
        Comparator<StatementLine> byPosition = Comparator.comparingInt(StatementLine::rowOrdinal);
        return lines.stream()
                .sorted(printed ? byPosition : Comparator.comparing(StatementLine::date).thenComparing(byPosition))
                .toList();
    }

    private static Map<LocalDate, BalancePoint> pointsOf(StatementOverview statement, List<StatementLine> lines) {
        TreeMap<LocalDate, BalancePoint> points = new TreeMap<>();
        Money running = statement.closingBalance().money();
        if (statement.openingBalance().isPresent()) {
            running = statement.openingBalance().get().money();
            points.put(statement.period().from(), new BalancePoint(
                    statement.period().from(), running, statement.openingBalance().get().source()));
        }
        for (StatementLine line : lines) {
            running = line.balanceAfter().isPresent() ? line.balanceAfter().get() : running.plus(line.amount());
            points.put(line.date(), new BalancePoint(line.date(), running, line.source()));
        }
        points.put(statement.period().to(), new BalancePoint(statement.period().to(),
                statement.closingBalance().money(), statement.closingBalance().source()));
        return points;
    }

    private static boolean overlaps(StatementPeriod period, DateRange range) {
        return !period.from().isAfter(range.to()) && !period.to().isBefore(range.from());
    }
}
