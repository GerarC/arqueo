package io.github.gerarc.arqueo.application.coverage.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A portfolio snapshot has no opening balance (ADR 0025): it takes no part in the balance chain, but it still covers
 * its days. Invented data: a made-up brokerage and amounts.
 */
class CoverageCalculatorSnapshotTest {

    private static final Account BROKERAGE =
            Account.identify(new Institution("example-broker"), AccountKind.BROKERAGE, "900077778888");

    private static LocalDate d(int month, int day) {
        return LocalDate.of(2026, month, day);
    }

    /** A statement with an opening balance, or a snapshot when {@code opening} is empty. */
    private static StatementOverview overview(LocalDate from, LocalDate to, String sha, String opening,
            String closing) {
        UUID documentId = FactIds.document(sha);
        Optional<SourcedMoney> openingBalance = opening == null
                ? Optional.empty()
                : Optional.of(new SourcedMoney(Money.of(opening, "COP"), new SourceRef(sha, 1, 1)));
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser",
                BROKERAGE, new StatementPeriod(from, to), openingBalance,
                new SourcedMoney(Money.of(closing, "COP"), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    private static AccountCoverage onlyLedger(CoverageReport report) {
        assertThat(report.accounts()).hasSize(1);
        return report.accounts().get(0);
    }

    @Test
    void aSnapshotWithoutAnOpeningBalanceAddsNoBreakBeforeTheNextStatement() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                overview(d(1, 1), d(1, 31), "1".repeat(64), "100.00", "400.00"),
                overview(d(2, 1), d(2, 28), "2".repeat(64), null, "999.00"),
                overview(d(3, 1), d(3, 31), "3".repeat(64), "123.45", "500.00")), List.of());

        assertThat(onlyLedger(report).balanceBreaks()).isEmpty();
    }

    @Test
    void aSnapshotWithoutAnOpeningBalanceAddsNoBreakAfterThePreviousStatement() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                overview(d(1, 1), d(1, 31), "4".repeat(64), "100.00", "400.00"),
                overview(d(2, 1), d(2, 28), "5".repeat(64), null, "999.00")), List.of());

        assertThat(onlyLedger(report).balanceBreaks()).isEmpty();
    }

    @Test
    void aSnapshotBetweenTwoStatementsCreatesNoBreakOnEitherSideAndTheDaysStayContiguous() {
        // The statements do not touch each other (the snapshot sits between them), so no break is compared.
        CoverageReport report = CoverageCalculator.calculate(List.of(
                overview(d(1, 1), d(1, 31), "6".repeat(64), "100.00", "400.00"),
                overview(d(2, 1), d(2, 28), "7".repeat(64), null, "999.00"),
                overview(d(3, 1), d(3, 31), "8".repeat(64), "555.00", "600.00")), List.of());

        assertThat(onlyLedger(report).balanceBreaks()).isEmpty();
        assertThat(onlyLedger(report).covered()).containsExactly(new DateRange(d(1, 1), d(3, 31)));
        assertThat(onlyLedger(report).gaps()).isEmpty();
    }

    @Test
    void twoStatementsWithOpeningBalancesStillProduceTheBreakThatASnapshotDoesNot() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                overview(d(1, 1), d(1, 31), "9".repeat(64), "100.00", "400.00"),
                overview(d(2, 1), d(2, 28), "a".repeat(64), "555.00", "600.00")), List.of());

        assertThat(onlyLedger(report).balanceBreaks()).singleElement().satisfies(breakOfTheChain -> {
            assertThat(breakOfTheChain.previousTo()).isEqualTo(d(1, 31));
            assertThat(breakOfTheChain.nextFrom()).isEqualTo(d(2, 1));
        });
    }

    @Test
    void theSnapshotStillCoversItsDaysAndIsListedAsADocument() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                overview(d(1, 1), d(1, 31), "b".repeat(64), "100.00", "400.00"),
                overview(d(2, 1), d(2, 15), "c".repeat(64), null, "999.00")), List.of());

        AccountCoverage coverage = onlyLedger(report);
        assertThat(coverage.covered()).containsExactly(new DateRange(d(1, 1), d(2, 15)));
        assertThat(coverage.documents()).hasSize(2);
        assertThat(coverage.coveredUntil()).isEqualTo(d(2, 15));
    }
}
