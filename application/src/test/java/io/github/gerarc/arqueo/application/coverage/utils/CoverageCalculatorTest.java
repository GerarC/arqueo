package io.github.gerarc.arqueo.application.coverage.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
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
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CoverageCalculatorTest {

    private static final String SHA_1 = "1".repeat(64);
    private static final String SHA_2 = "2".repeat(64);
    private static final String SHA_3 = "3".repeat(64);
    private static final String SHA_4 = "4".repeat(64);
    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
    private static final Account CARD =
            Account.identify(new Institution("example-card"), AccountKind.CREDIT_CARD, "900033334444");

    private static LocalDate d(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }

    private static StatementOverview statement(Account account, LocalDate from, LocalDate to, String sha,
            String opening, String closing) {
        return statement(account, from, to, sha, Money.of(opening, "COP"), Money.of(closing, "COP"));
    }

    private static StatementOverview statement(Account account, LocalDate from, LocalDate to, String sha,
            Money opening, Money closing) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser",
                account, new StatementPeriod(from, to), Optional.of(new SourcedMoney(opening, new SourceRef(sha, 1, 1))),
                new SourcedMoney(closing, new SourceRef(sha, 1, 2)), ReconciliationStatus.RECONCILED);
    }

    private static AccountCoverage only(CoverageReport report, Account account) {
        return report.accounts().stream()
                .filter(coverage -> coverage.account().equals(account))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void noStatementsGivesAnEmptyReport() {
        CoverageReport report = CoverageCalculator.calculate(List.of(), List.of());

        assertThat(report.accounts()).isEmpty();
        assertThat(report.rejectedDocuments()).isEmpty();
    }

    @Test
    void aSingleStatementCoversItsPeriodWithoutGapsOrBreaks() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "100", "150")), List.of());

        AccountCoverage coverage = report.accounts().get(0);
        assertThat(coverage.accountId()).isEqualTo(FactIds.account(SAVINGS));
        assertThat(coverage.firstDate()).isEqualTo(d(2026, 1, 1));
        assertThat(coverage.coveredUntil()).isEqualTo(d(2026, 1, 31));
        assertThat(coverage.covered()).containsExactly(new DateRange(d(2026, 1, 1), d(2026, 1, 31)));
        assertThat(coverage.gaps()).isEmpty();
        assertThat(coverage.balanceBreaks()).isEmpty();
        assertThat(coverage.documents()).singleElement()
                .satisfies(document -> assertThat(document.sha256()).isEqualTo(SHA_1));
    }

    @Test
    void quarterlyAndMonthlyStatementsOfDifferentAccountsAreReportedSeparately() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 3, 31), SHA_1, "100", "400"),
                statement(CARD, d(2026, 4, 1), d(2026, 4, 30), SHA_2, "0", "500"),
                statement(CARD, d(2026, 5, 1), d(2026, 5, 31), SHA_3, "500", "700")), List.of());

        assertThat(report.accounts()).hasSize(2);
        assertThat(report.accounts()).extracting(AccountCoverage::account)
                .containsExactly(SAVINGS, CARD);

        AccountCoverage quarterly = only(report, SAVINGS);
        assertThat(quarterly.covered()).containsExactly(new DateRange(d(2026, 1, 1), d(2026, 3, 31)));
        assertThat(quarterly.documents()).hasSize(1);

        AccountCoverage monthly = only(report, CARD);
        assertThat(monthly.covered()).containsExactly(new DateRange(d(2026, 4, 1), d(2026, 5, 31)));
        assertThat(monthly.documents()).hasSize(2);
        assertThat(monthly.gaps()).isEmpty();
        assertThat(monthly.balanceBreaks()).isEmpty();
    }

    @Test
    void aPeriodCrossingTheYearEndCoversBothSidesOfIt() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 12, 15), d(2027, 1, 15), SHA_1, "100", "200")), List.of());

        AccountCoverage coverage = report.accounts().get(0);
        assertThat(coverage.covers(d(2026, 12, 31))).isTrue();
        assertThat(coverage.covers(d(2027, 1, 1))).isTrue();
        assertThat(coverage.covers(d(2026, 12, 14))).isFalse();
    }

    @Test
    void overlappingStatementsMergeIntoOneCoveredRun() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "100", "150"),
                statement(SAVINGS, d(2026, 1, 15), d(2026, 2, 28), SHA_2, "120", "300")), List.of());

        AccountCoverage coverage = report.accounts().get(0);
        assertThat(coverage.covered()).containsExactly(new DateRange(d(2026, 1, 1), d(2026, 2, 28)));
        assertThat(coverage.gaps()).isEmpty();
        assertThat(coverage.documents()).hasSize(2);
    }

    @Test
    void aStatementInsideAnotherDoesNotShortenTheCoveredRun() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 3, 31), SHA_1, "100", "300"),
                statement(SAVINGS, d(2026, 2, 1), d(2026, 2, 28), SHA_2, "150", "200")), List.of());

        assertThat(report.accounts().get(0).covered())
                .containsExactly(new DateRange(d(2026, 1, 1), d(2026, 3, 31)));
    }

    @Test
    void adjacentStatementsMergeWithoutAGap() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "100", "150"),
                statement(SAVINGS, d(2026, 2, 1), d(2026, 2, 28), SHA_2, "150", "180")), List.of());

        AccountCoverage coverage = report.accounts().get(0);
        assertThat(coverage.covered()).containsExactly(new DateRange(d(2026, 1, 1), d(2026, 2, 28)));
        assertThat(coverage.gaps()).isEmpty();
    }

    @Test
    void anInternalGapIsReportedBetweenTwoCoveredRuns() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "100", "150"),
                statement(SAVINGS, d(2026, 3, 1), d(2026, 3, 31), SHA_2, "150", "180")), List.of());

        AccountCoverage coverage = report.accounts().get(0);
        assertThat(coverage.covered()).containsExactly(
                new DateRange(d(2026, 1, 1), d(2026, 1, 31)),
                new DateRange(d(2026, 3, 1), d(2026, 3, 31)));
        assertThat(coverage.gaps()).containsExactly(new DateRange(d(2026, 2, 1), d(2026, 2, 28)));
        assertThat(coverage.covers(d(2026, 2, 15))).isFalse();
        assertThat(coverage.coveredUntil()).isEqualTo(d(2026, 3, 31));
    }

    @Test
    void daysAfterTheLastCoveredDayAreNotReportedAsAGap() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "100", "150")), List.of());

        AccountCoverage coverage = report.accounts().get(0);
        assertThat(coverage.gaps()).isEmpty();
        assertThat(coverage.coveredUntil()).isEqualTo(d(2026, 1, 31));
    }

    @Test
    void theYearEndDayIsCoveredOnlyWhenAStatementContainsIt() {
        CoverageReport withDecember = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 12, 1), d(2026, 12, 31), SHA_1, "100", "150")), List.of());
        CoverageReport withoutDecember = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 11, 30), SHA_2, "100", "150")), List.of());

        assertThat(withDecember.accounts().get(0).covers(d(2026, 12, 31))).isTrue();
        assertThat(withoutDecember.accounts().get(0).covers(d(2026, 12, 31))).isFalse();
    }

    @Test
    void aBalanceBreakIsReportedForStrictlyAdjacentStatementsThatDoNotChain() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "100", "100"),
                statement(SAVINGS, d(2026, 2, 1), d(2026, 2, 28), SHA_2, "90", "120")), List.of());

        assertThat(report.accounts().get(0).balanceBreaks()).singleElement().satisfies(breakPoint -> {
            assertThat(breakPoint.previousTo()).isEqualTo(d(2026, 1, 31));
            assertThat(breakPoint.nextFrom()).isEqualTo(d(2026, 2, 1));
            assertThat(breakPoint.previousClosing()).isEqualTo(Money.of("100", "COP"));
            assertThat(breakPoint.nextOpening()).isEqualTo(Money.of("90", "COP"));
        });
    }

    @Test
    void equalBalancesWrittenWithDifferentScaleAreNotABreak() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "100", "10"),
                statement(SAVINGS, d(2026, 2, 1), d(2026, 2, 28), SHA_2, "10.00", "30")), List.of());

        assertThat(report.accounts().get(0).balanceBreaks()).isEmpty();
    }

    @Test
    void noBalanceBreakWhenThePeriodsLeaveADayBetweenThem() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "100", "100"),
                statement(SAVINGS, d(2026, 2, 2), d(2026, 2, 28), SHA_2, "5", "9")), List.of());

        assertThat(report.accounts().get(0).balanceBreaks()).isEmpty();
        assertThat(report.accounts().get(0).gaps()).containsExactly(new DateRange(d(2026, 2, 1), d(2026, 2, 1)));
    }

    /** Each currency is its own ledger (ADR 0024 and the per-currency decision): a USD statement never breaks a COP one. */
    @Test
    void aStatementInAnotherCurrencyIsAnotherLedgerAndNeverABreakOfThisOne() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1,
                        Money.of("100", "COP"), Money.of("100", "COP")),
                statement(SAVINGS, d(2026, 2, 1), d(2026, 2, 28), SHA_2,
                        Money.of("100", "USD"), Money.of("120", "USD"))), List.of());

        assertThat(report.accounts()).hasSize(2);
        assertThat(report.accounts()).allSatisfy(coverage -> assertThat(coverage.balanceBreaks()).isEmpty());
    }

    @Test
    void theUsdLedgerHasItsOwnGapAndBreakWhileThePesoLedgerIsUnaffected() {
        String sha5 = "5".repeat(64);
        String sha6 = "6".repeat(64);
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "10", "100"),
                statement(SAVINGS, d(2026, 2, 1), d(2026, 2, 28), SHA_2, "100", "130"),
                statement(SAVINGS, d(2026, 3, 1), d(2026, 3, 31), SHA_3, "130", "150"),
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_4,
                        Money.of("5", "USD"), Money.of("50", "USD")),
                statement(SAVINGS, d(2026, 2, 1), d(2026, 2, 28), sha5,
                        Money.of("60", "USD"), Money.of("70", "USD")),
                statement(SAVINGS, d(2026, 4, 1), d(2026, 4, 30), sha6,
                        Money.of("70", "USD"), Money.of("80", "USD"))), List.of());

        assertThat(report.accounts()).extracting(coverage -> coverage.currency().getCurrencyCode())
                .containsExactly("COP", "USD");
        AccountCoverage pesos = report.accounts().get(0);
        AccountCoverage dollars = report.accounts().get(1);
        assertThat(pesos.covered()).containsExactly(new DateRange(d(2026, 1, 1), d(2026, 3, 31)));
        assertThat(pesos.gaps()).isEmpty();
        assertThat(pesos.balanceBreaks()).isEmpty();
        assertThat(dollars.gaps()).containsExactly(new DateRange(d(2026, 3, 1), d(2026, 3, 31)));
        assertThat(dollars.balanceBreaks()).singleElement().satisfies(breakPoint -> {
            assertThat(breakPoint.previousClosing()).isEqualTo(Money.of("50", "USD"));
            assertThat(breakPoint.nextOpening()).isEqualTo(Money.of("60", "USD"));
        });
    }

    @Test
    void documentsAreSortedByPeriodThenByHash() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(SAVINGS, d(2026, 2, 1), d(2026, 2, 28), SHA_4, "1", "2"),
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_3, "1", "2"),
                statement(SAVINGS, d(2026, 2, 1), d(2026, 2, 28), SHA_2, "1", "2")), List.of());

        assertThat(report.accounts().get(0).documents())
                .extracting(document -> document.sha256())
                .containsExactly(SHA_3, SHA_2, SHA_4);
    }

    @Test
    void rejectedDocumentsArePassedThroughUnchanged() {
        DocumentOverview rejected = new DocumentOverview(FactIds.document(SHA_4), SHA_4,
                DocumentStatus.FAILED, "statement.parse.layoutChanged", Map.of("page", "1"));

        CoverageReport report = CoverageCalculator.calculate(List.of(), List.of(rejected));

        assertThat(report.rejectedDocuments()).containsExactly(rejected);
    }

    @Test
    void theAccountsAreOrderedByInstitutionCode() {
        CoverageReport report = CoverageCalculator.calculate(List.of(
                statement(CARD, d(2026, 1, 1), d(2026, 1, 31), SHA_1, "1", "2"),
                statement(SAVINGS, d(2026, 1, 1), d(2026, 1, 31), SHA_2, "1", "2")), List.of());

        assertThat(report.accounts()).extracting(AccountCoverage::account)
                .containsExactly(SAVINGS, CARD);
    }
}
