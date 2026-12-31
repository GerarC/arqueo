package io.github.gerarc.arqueo.application.coverage.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CoverageReportDatesTest {

    @Test
    void aLateAccountHoldsTheCompleteDateBackAndAClosedOneDoesNot() {
        AccountCoverage upToDate = until("0001", LocalDate.of(2025, 6, 30));
        AccountCoverage late = until("0002", LocalDate.of(2025, 5, 31));
        AccountCoverage closed = until("0003", LocalDate.of(2024, 1, 31));

        CoverageReport report = new CoverageReport(List.of(upToDate, late, closed), List.of());

        assertThat(report.completeUntil()).contains(LocalDate.of(2025, 5, 31));
        assertThat(report.lagging()).containsExactly(late);
    }

    @Test
    void nothingImportedIsCompleteUpToNoDate() {
        CoverageReport report = new CoverageReport(List.of(), List.of());

        assertThat(report.completeUntil()).isEmpty();
        assertThat(report.lagging()).isEmpty();
    }

    private static AccountCoverage until(String last4, LocalDate date) {
        Account account = Account.identifyByLast4(new Institution("example"), AccountKind.SAVINGS, last4);
        return new AccountCoverage(UUID.randomUUID(), account, Currency.getInstance("COP"), date.minusMonths(1), date,
                List.of(), List.of(), List.of(), List.of());
    }
}
