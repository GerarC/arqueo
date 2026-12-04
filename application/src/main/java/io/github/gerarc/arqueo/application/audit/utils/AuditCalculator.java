package io.github.gerarc.arqueo.application.audit.utils;

import static io.github.gerarc.arqueo.application.audit.utils.constants.AuditCalculatorConstants.TOLERANCE;

import io.github.gerarc.arqueo.domain.audit.model.BalanceJump;
import io.github.gerarc.arqueo.domain.audit.model.DuplicateGroup;
import io.github.gerarc.arqueo.domain.audit.model.StatementCheck;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.utils.DescriptionKey;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Pure checks over the stored statements and their lines.
 */
public final class AuditCalculator {

    private AuditCalculator() {
    }

    /**
     * The statements whose period overlaps the range, each with the net of its lines, newest first.
     */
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
            byStatement.computeIfAbsent(line.statementId(), _ -> new ArrayList<>()).add(line);
        }
        List<BalanceJump> jumps = new ArrayList<>();
        for (List<StatementLine> statement : byStatement.values()) {
            for (int i = 1; i < statement.size(); i++) {
                jumpBetween(statement.get(i - 1), statement.get(i)).ifPresent(jumps::add);
            }
        }
        jumps.sort(Comparator.comparing(BalanceJump::date).reversed());
        return jumps;
    }

    /**
     * The jump between two consecutive lines, when both print a balance in the same currency and it does not add up.
     */
    private static Optional<BalanceJump> jumpBetween(StatementLine previous, StatementLine current) {
        Optional<Money> beforeBalance = previous.balanceAfter();
        Optional<Money> printedBalance = current.balanceAfter();
        if (beforeBalance.isEmpty() || printedBalance.isEmpty()) {
            return Optional.empty();
        }
        Money before = beforeBalance.get();
        Money printed = printedBalance.get();
        if (!before.currency().equals(printed.currency())
                || !before.currency().equals(current.amount().currency())) {
            return Optional.empty();
        }
        Money expected = before.plus(current.amount());
        if (printed.minus(expected).amount().abs().compareTo(TOLERANCE) <= 0) {
            return Optional.empty();
        }
        return Optional.of(new BalanceJump(current.accountId(), current.date(), current.description(), expected,
                printed));
    }

    /**
     * Distinct movements booked in the range that share account, date, amount and description (digits ignored), newest
     * first. Two different merchants that charge the same amount on the same day are not duplicates.
     */
    public static List<DuplicateGroup> duplicates(List<StatementLine> lines, DateRange range) {
        record Key(UUID accountId, java.time.LocalDate date, Money amount, String descriptionKey) {
        }
        Set<UUID> seen = new HashSet<>();
        Map<Key, List<StatementLine>> groups = new LinkedHashMap<>();
        for (StatementLine line : lines) {
            if (range.contains(line.date()) && seen.add(line.movementId())) {
                groups.computeIfAbsent(new Key(line.accountId(), line.date(), line.amount(),
                                DescriptionKey.of(line.description())),
                        _ -> new ArrayList<>()).add(line);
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
