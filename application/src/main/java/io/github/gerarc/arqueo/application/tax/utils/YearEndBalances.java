package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Finds the balance of every ledger at 31 December. Order of preference per ledger: a statement that ends on that
 * day; the opening balance of the statement that starts the next day; the latest statement that ends before it;
 * a statement that spans it (its closing balance is later than the day). Only the first two are exact. A ledger
 * whose statements all start after the day is left out.
 */
public final class YearEndBalances {

    private YearEndBalances() {
    }

    public static List<LedgerBalance> at(int year, List<StatementOverview> overviews) {
        LocalDate end = LocalDate.of(year, 12, 31);
        Map<String, List<StatementOverview>> ledgers = new LinkedHashMap<>();
        for (StatementOverview overview : overviews) {
            ledgers.computeIfAbsent(overview.accountId() + "|" + overview.currency(), k -> new ArrayList<>())
                    .add(overview);
        }
        List<LedgerBalance> result = new ArrayList<>();
        for (List<StatementOverview> ledger : ledgers.values()) {
            pick(end, ledger).ifPresent(result::add);
        }
        return result;
    }

    private static Optional<LedgerBalance> pick(LocalDate end, List<StatementOverview> ledger) {
        Optional<StatementOverview> ending = ledger.stream().filter(s -> s.period().to().equals(end))
                .max(Comparator.comparing(YearEndBalances::preferReconciled));
        if (ending.isPresent()) {
            return Optional.of(closing(ending.get(), true));
        }
        Optional<StatementOverview> next = ledger.stream()
                .filter(s -> s.period().from().equals(end.plusDays(1)) && s.openingBalance().isPresent()).findFirst();
        if (next.isPresent()) {
            StatementOverview s = next.get();
            Money opening = s.openingBalance().orElseThrow().money();
            return Optional.of(new LedgerBalance(s.accountId(), s.account(), opening, end, true,
                    s.reconciliation() == ReconciliationStatus.RECONCILED));
        }
        Optional<StatementOverview> before = ledger.stream().filter(s -> s.period().to().isBefore(end))
                .max(Comparator.comparing(s -> s.period().to()));
        if (before.isPresent()) {
            return Optional.of(closing(before.get(), false));
        }
        return ledger.stream().filter(s -> !s.period().from().isAfter(end)).findFirst()
                .map(s -> closing(s, false));
    }

    private static int preferReconciled(StatementOverview s) {
        return s.reconciliation() == ReconciliationStatus.RECONCILED ? 1 : 0;
    }

    private static LedgerBalance closing(StatementOverview s, boolean exact) {
        return new LedgerBalance(s.accountId(), s.account(), s.closingBalance().money(), s.period().to(), exact,
                s.reconciliation() == ReconciliationStatus.RECONCILED);
    }
}
