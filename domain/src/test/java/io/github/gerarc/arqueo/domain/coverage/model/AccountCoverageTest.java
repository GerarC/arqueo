package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AccountCoverageTest {

    private static final Currency CURRENCY = Currency.getInstance("COP");

    private static final Account ACCOUNT =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");

    private static CoveredDocument document(String sha, LocalDate from, LocalDate to) {
        return new CoveredDocument(FactIds.document(sha), sha, "example-parser",
                new StatementPeriod(from, to), ReconciliationStatus.RECONCILED);
    }

    /** January and March covered, February is a gap; a second statement overlaps January. */
    private static AccountCoverage coverage() {
        CoveredDocument january = document("a".repeat(64), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
        CoveredDocument lateJanuary = document("b".repeat(64), LocalDate.of(2026, 1, 20),
                LocalDate.of(2026, 2, 5));
        CoveredDocument march = document("c".repeat(64), LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
        return new AccountCoverage(
                ACCOUNT.id(),
                ACCOUNT,
                CURRENCY,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 31),
                List.of(new DateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 5)),
                        new DateRange(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31))),
                List.of(new DateRange(LocalDate.of(2026, 2, 6), LocalDate.of(2026, 2, 28))),
                List.of(january, lateJanuary, march),
                List.of());
    }

    @Test
    void coversReturnsTrueOnlyInsideACoveredRunIncludingItsEnds() {
        AccountCoverage coverage = coverage();

        assertThat(coverage.covers(LocalDate.of(2026, 1, 1))).isTrue();
        assertThat(coverage.covers(LocalDate.of(2026, 2, 5))).isTrue();
        assertThat(coverage.covers(LocalDate.of(2026, 3, 31))).isTrue();
        assertThat(coverage.covers(LocalDate.of(2026, 2, 6))).isFalse();
        assertThat(coverage.covers(LocalDate.of(2026, 2, 28))).isFalse();
        assertThat(coverage.covers(LocalDate.of(2025, 12, 31))).isFalse();
    }

    @Test
    void statementsCoveringReturnsEveryStatementWhosePeriodContainsTheDay() {
        AccountCoverage coverage = coverage();

        assertThat(coverage.statementsCovering(LocalDate.of(2026, 1, 25)))
                .extracting(CoveredDocument::sha256)
                .containsExactly("a".repeat(64), "b".repeat(64));
        assertThat(coverage.statementsCovering(LocalDate.of(2026, 1, 5)))
                .extracting(CoveredDocument::sha256)
                .containsExactly("a".repeat(64));
    }

    @Test
    void statementsCoveringAGapDayIsEmpty() {
        assertThat(coverage().statementsCovering(LocalDate.of(2026, 2, 15))).isEmpty();
    }

    @Test
    void coverageOfAYearEndDayIsDecidedByTheStatementsOfThatYear() {
        CoveredDocument december = new CoveredDocument(FactIds.document("d".repeat(64)), "d".repeat(64),
                "example-parser", new StatementPeriod(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)),
                ReconciliationStatus.RECONCILED);
        AccountCoverage coverage = new AccountCoverage(ACCOUNT.id(), ACCOUNT, CURRENCY,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                List.of(new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))), List.of(),
                List.of(december), List.of());

        assertThat(coverage.covers(LocalDate.of(2026, 12, 31))).isTrue();
        assertThat(coverage.covers(LocalDate.of(2027, 1, 1))).isFalse();
    }
}
