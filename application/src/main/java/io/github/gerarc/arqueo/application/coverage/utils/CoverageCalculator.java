package io.github.gerarc.arqueo.application.coverage.utils;

import static io.github.gerarc.arqueo.application.coverage.utils.constants.CoverageCalculatorConstants.BY_ACCOUNT;
import static io.github.gerarc.arqueo.application.coverage.utils.constants.CoverageCalculatorConstants.BY_PERIOD_THEN_HASH;

import io.github.gerarc.arqueo.application.coverage.model.LedgerKey;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.coverage.model.BalanceBreak;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.coverage.model.CoveredDocument;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Works out, per ledger (account and currency), which days are covered by stored statements (ADR 0019). Pure.
 * An account with statements in several currencies has one coverage per currency: the covered days, gaps and balance
 * breaks of one currency never depend on another.
 *
 * <p>Covered runs are the union of the inclusive periods, merging overlapping and adjacent ones
 * ({@code next.from <= previous.to + 1}). A gap is an uncovered run between two covered runs; the days
 * after the last covered day are not a gap, they are reported through {@code coveredUntil}. A balance
 * break is reported only for statements that follow each other day by day and do not chain.
 */
public final class CoverageCalculator {

    private CoverageCalculator() {
    }

    public static CoverageReport calculate(List<StatementOverview> statements, List<DocumentOverview> rejected) {
        Map<LedgerKey, List<StatementOverview>> byLedger = new LinkedHashMap<>();
        for (StatementOverview statement : statements) {
            byLedger.computeIfAbsent(new LedgerKey(statement.accountId(), statement.currency()),
                    _ -> new ArrayList<>()).add(statement);
        }
        List<AccountCoverage> accounts = byLedger.entrySet().stream()
                .map(entry -> coverageOf(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(AccountCoverage::account, BY_ACCOUNT)
                        .thenComparing(coverage -> coverage.currency().getCurrencyCode()))
                .toList();
        return new CoverageReport(accounts, rejected);
    }

    private static AccountCoverage coverageOf(LedgerKey ledger, List<StatementOverview> statements) {
        List<StatementOverview> sorted = statements.stream().sorted(BY_PERIOD_THEN_HASH).toList();

        List<DateRange> covered = getCoveredDateRanges(sorted);
        List<DateRange> gaps = getGapDateRanges(covered);

        List<CoveredDocument> documents = sorted.stream()
                .map(s -> new CoveredDocument(s.documentId(), s.sha256(), s.parserId(), s.period(),
                        s.reconciliation()))
                .toList();

        List<BalanceBreak> breaks = getBalanceBreaks(sorted);
        breaks.sort(Comparator.comparing(BalanceBreak::nextFrom).thenComparing(BalanceBreak::previousTo));

        return new AccountCoverage(ledger.accountId(), sorted.getFirst().account(), ledger.currency(), covered.getFirst().from(),
                last(covered).to(), covered, gaps, documents, breaks);
    }

    private static List<BalanceBreak> getBalanceBreaks(List<StatementOverview> sorted) {
        List<BalanceBreak> breaks = new ArrayList<>();
        for (StatementOverview previous : sorted) {
            for (StatementOverview next : sorted) {
                // A statement without an opening balance (a snapshot) takes no part in the balance chain.
                if (next.period().from().equals(previous.period().to().plusDays(1))
                        && previous.openingBalance().isPresent() && next.openingBalance().isPresent()
                        && !chains(previous, next)) {
                    breaks.add(new BalanceBreak(previous.documentId(), next.documentId(),
                            previous.period().to(), next.period().from(),
                            previous.closingBalance().money(), next.openingBalance().orElseThrow().money()));
                }
            }
        }
        return breaks;
    }

    private static List<DateRange> getGapDateRanges(List<DateRange> covered) {
        List<DateRange> gaps = new ArrayList<>();
        for (int i = 1; i < covered.size(); i++) {
            gaps.add(new DateRange(covered.get(i - 1).to().plusDays(1), covered.get(i).from().minusDays(1)));
        }
        return gaps;
    }

    private static List<DateRange> getCoveredDateRanges(List<StatementOverview> sorted) {
        List<DateRange> covered = new ArrayList<>();
        for (StatementOverview statement : sorted) {
            LocalDate from = statement.period().from();
            LocalDate to = statement.period().to();
            if (!covered.isEmpty() && !from.isAfter(last(covered).to().plusDays(1))) {
                DateRange previous = covered.removeLast();
                covered.add(new DateRange(previous.from(), to.isAfter(previous.to()) ? to : previous.to()));
            } else {
                covered.add(new DateRange(from, to));
            }
        }
        return covered;
    }

    private static boolean chains(StatementOverview previous, StatementOverview next) {
        Money closing = previous.closingBalance().money();
        Money opening = next.openingBalance().orElseThrow().money();
        return closing.currency().equals(opening.currency()) && closing.amount().compareTo(opening.amount()) == 0;
    }

    private static DateRange last(List<DateRange> ranges) {
        return ranges.getLast();
    }
}
