package io.github.gerarc.arqueo.application.audit.utils;

import io.github.gerarc.arqueo.domain.audit.model.BalanceJump;
import io.github.gerarc.arqueo.domain.audit.model.DuplicateGroup;
import io.github.gerarc.arqueo.domain.audit.model.StatementCheck;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Pure checks over the stored statements and their lines. */
public final class AuditCalculator {

    /** Printed balances that differ from the expected one by at most this amount are rounding noise. */
    private static final BigDecimal TOLERANCE = new BigDecimal("0.01");

    private AuditCalculator() {
    }

    /** The statements whose period overlaps the range, each with the net of its lines, newest first. */
    public static List<StatementCheck> statementChecks(List<StatementOverview> overviews, List<StatementLine> lines,
            DateRange range) {
        Map<UUID, BigDecimal> net = new HashMap<>();
        for (StatementLine line : lines) {
            net.merge(line.statementId(), line.amount().amount(), BigDecimal::add);
        }
        return overviews.stream()
                .filter(overview -> !overview.period().to().isBefore(range.from())
                        && !overview.period().from().isAfter(range.to()))
                .map(overview -> new StatementCheck(overview.accountId(), overview.account().kind(),
                        overview.currency(), overview.period(), overview.parserId(), overview.sha256(),
                        overview.openingBalance().map(balance -> balance.money().amount()),
                        overview.closingBalance().money().amount(),
                        net.getOrDefault(overview.statementId(), BigDecimal.ZERO), overview.reconciliation()))
                .sorted(Comparator.comparing((StatementCheck check) -> check.period().to()).reversed())
                .toList();
    }

    /**
     * Consecutive lines of one statement that both print a balance (in the same currency) where the previous
     * balance plus the amount is not the balance printed.
     */
    public static List<BalanceJump> balanceJumps(List<StatementLine> lines) {
        Map<UUID, List<StatementLine>> byStatement = new LinkedHashMap<>();
        for (StatementLine line : lines) {
            byStatement.computeIfAbsent(line.statementId(), id -> new ArrayList<>()).add(line);
        }
        List<BalanceJump> jumps = new ArrayList<>();
        for (List<StatementLine> statement : byStatement.values()) {
            for (int i = 1; i < statement.size(); i++) {
                StatementLine previous = statement.get(i - 1);
                StatementLine current = statement.get(i);
                if (previous.balanceAfter().isEmpty() || current.balanceAfter().isEmpty()) {
                    continue;
                }
                Money before = previous.balanceAfter().get();
                Money printed = current.balanceAfter().get();
                if (!before.currency().equals(printed.currency())
                        || !before.currency().equals(current.amount().currency())) {
                    continue;
                }
                Money expected = before.plus(current.amount());
                if (printed.minus(expected).amount().abs().compareTo(TOLERANCE) > 0) {
                    jumps.add(new BalanceJump(current.accountId(), current.date(), current.description(), expected,
                            printed));
                }
            }
        }
        jumps.sort(Comparator.comparing(BalanceJump::date).reversed());
        return jumps;
    }

    /** Distinct movements booked in the range that share account, date and amount, newest first. */
    public static List<DuplicateGroup> duplicates(List<StatementLine> lines, DateRange range) {
        record Key(UUID accountId, java.time.LocalDate date, Money amount) {
        }
        Set<UUID> seen = new HashSet<>();
        Map<Key, List<StatementLine>> groups = new LinkedHashMap<>();
        for (StatementLine line : lines) {
            if (range.contains(line.date()) && seen.add(line.movementId())) {
                groups.computeIfAbsent(new Key(line.accountId(), line.date(), line.amount()),
                        key -> new ArrayList<>()).add(line);
            }
        }
        return groups.entrySet().stream()
                .filter(entry -> entry.getValue().size() > 1)
                .map(entry -> new DuplicateGroup(entry.getKey().accountId(), entry.getKey().date(),
                        entry.getKey().amount(), entry.getValue().size(), entry.getValue().getFirst().description()))
                .sorted(Comparator.comparing(DuplicateGroup::date).reversed())
                .toList();
    }
}
