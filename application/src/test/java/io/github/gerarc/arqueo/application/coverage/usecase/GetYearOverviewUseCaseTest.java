package io.github.gerarc.arqueo.application.coverage.usecase;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.coverage.model.YearOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GetYearOverviewUseCaseTest {

    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
    private static final Account CARD =
            Account.identify(new Institution("example-card"), AccountKind.CREDIT_CARD, "900033334444");
    private static final Account FUND =
            Account.identify(new Institution("example-fund"), AccountKind.INVESTMENT_FUND, "900055556666");

    private static LocalDate d(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }

    private static StatementOverview statement(Account account, LocalDate from, LocalDate to, String sha,
            String opening, String closing) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser",
                account, new StatementPeriod(from, to),
                Optional.of(new SourcedMoney(Money.of(opening, "COP"), new SourceRef(sha, 1, 1))),
                new SourcedMoney(Money.of(closing, "COP"), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    private static DocumentOverview rejected(String sha) {
        return new DocumentOverview(FactIds.document(sha), sha, DocumentStatus.FAILED,
                "parse.dateOutsidePeriod", Map.of("day", "31", "month", "2"));
    }

    private static YearOverview overview(int year, List<StatementOverview> statements,
            List<DocumentOverview> rejected, Map<UUID, String> aliases) {
        return new GetYearOverviewUseCase(new FakeStatements(statements), new FakeDocuments(rejected),
                new FakeAccounts(aliases)).getYearOverview(year);
    }

    private static AccountYear accountYear(YearOverview overview, Account account) {
        return overview.accounts().stream()
                .filter(year -> year.account().equals(account))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void coversYearEndIsTrueOnlyWhenAStatementContainsDecember31OfTheYear() {
        List<StatementOverview> statements = List.of(
                statement(SAVINGS, d(2024, 12, 1), d(2024, 12, 31), "1".repeat(64), "100.00", "200.00"),
                statement(SAVINGS, d(2025, 1, 1), d(2025, 1, 31), "2".repeat(64), "200.00", "300.00"));

        assertThat(accountYear(overview(2024, statements, List.of(), Map.of()), SAVINGS).coversYearEnd()).isTrue();
        assertThat(accountYear(overview(2025, statements, List.of(), Map.of()), SAVINGS).coversYearEnd()).isFalse();
    }

    @Test
    void theYearShowsOnlyTheStatementsThatTouchIt() {
        List<StatementOverview> statements = List.of(
                statement(SAVINGS, d(2024, 12, 1), d(2024, 12, 31), "1".repeat(64), "100.00", "200.00"),
                statement(SAVINGS, d(2025, 1, 1), d(2025, 1, 31), "2".repeat(64), "200.00", "300.00"),
                statement(SAVINGS, d(2025, 2, 1), d(2025, 2, 28), "3".repeat(64), "300.00", "400.00"));

        AccountYear year = accountYear(overview(2025, statements, List.of(), Map.of()), SAVINGS);

        assertThat(year.statements()).extracting(document -> document.sha256())
                .containsExactly("2".repeat(64), "3".repeat(64));
        assertThat(year.covered()).containsExactly(new DateRange(d(2025, 1, 1), d(2025, 2, 28)));
        assertThat(year.gaps()).isEmpty();
    }

    @Test
    void aStatementCrossingTheYearStartAppearsInBothYearsWithClippedCoverage() {
        List<StatementOverview> statements = List.of(
                statement(SAVINGS, d(2024, 12, 15), d(2025, 1, 14), "4".repeat(64), "100.00", "150.00"));

        assertThat(accountYear(overview(2024, statements, List.of(), Map.of()), SAVINGS).covered())
                .containsExactly(new DateRange(d(2024, 12, 15), d(2024, 12, 31)));
        assertThat(accountYear(overview(2025, statements, List.of(), Map.of()), SAVINGS).covered())
                .containsExactly(new DateRange(d(2025, 1, 1), d(2025, 1, 14)));
    }

    @Test
    void gapsAreClippedToTheYearTheyFallIn() {
        // The gap runs from 2024-12-21 to 2025-01-10, so it is split between the two years.
        List<StatementOverview> statements = List.of(
                statement(CARD, d(2024, 11, 1), d(2024, 12, 20), "5".repeat(64), "0.00", "50.00"),
                statement(CARD, d(2025, 1, 11), d(2025, 2, 28), "6".repeat(64), "50.00", "80.00"));

        AccountYear first = accountYear(overview(2024, statements, List.of(), Map.of()), CARD);
        AccountYear second = accountYear(overview(2025, statements, List.of(), Map.of()), CARD);

        assertThat(first.gaps()).containsExactly(new DateRange(d(2024, 12, 21), d(2024, 12, 31)));
        assertThat(second.gaps()).containsExactly(new DateRange(d(2025, 1, 1), d(2025, 1, 10)));
        assertThat(second.covered()).containsExactly(new DateRange(d(2025, 1, 11), d(2025, 2, 28)));
    }

    @Test
    void aBalanceBreakIsKeptWhenItsEarlierSideEndsInTheYear() {
        List<StatementOverview> statements = List.of(
                statement(SAVINGS, d(2024, 12, 1), d(2024, 12, 31), "7".repeat(64), "100.00", "500.00"),
                statement(SAVINGS, d(2025, 1, 1), d(2025, 1, 31), "8".repeat(64), "600.00", "700.00"));

        assertThat(accountYear(overview(2024, statements, List.of(), Map.of()), SAVINGS).balanceBreaks())
                .singleElement()
                .satisfies(brk -> {
                    assertThat(brk.previousTo()).isEqualTo(d(2024, 12, 31));
                    assertThat(brk.nextFrom()).isEqualTo(d(2025, 1, 1));
                });
    }

    @Test
    void aBalanceBreakIsKeptWhenItsLaterSideStartsInTheYear() {
        List<StatementOverview> statements = List.of(
                statement(SAVINGS, d(2024, 12, 1), d(2024, 12, 31), "9".repeat(64), "100.00", "500.00"),
                statement(SAVINGS, d(2025, 1, 1), d(2025, 1, 31), "a".repeat(64), "600.00", "700.00"));

        assertThat(accountYear(overview(2025, statements, List.of(), Map.of()), SAVINGS).balanceBreaks())
                .hasSize(1);
    }

    @Test
    void aBalanceBreakEntirelyInAnotherYearIsNotShown() {
        // The break sits between two 2023 statements; the account only reaches 2024 through a later statement.
        List<StatementOverview> statements = List.of(
                statement(FUND, d(2023, 1, 1), d(2023, 1, 31), "b".repeat(64), "100.00", "10.00"),
                statement(FUND, d(2023, 2, 1), d(2023, 2, 28), "c".repeat(64), "99.00", "20.00"),
                statement(FUND, d(2024, 6, 1), d(2024, 6, 30), "e1".repeat(32), "20.00", "30.00"));

        assertThat(accountYear(overview(2024, statements, List.of(), Map.of()), FUND).balanceBreaks()).isEmpty();
        assertThat(accountYear(overview(2023, statements, List.of(), Map.of()), FUND).balanceBreaks())
                .hasSize(1);
    }

    @Test
    void rejectedDocumentsAreIncludedRegardlessOfTheYear() {
        DocumentOverview failed = rejected("d".repeat(64));

        assertThat(overview(2025, List.of(), List.of(failed), Map.of()).rejectedDocuments())
                .containsExactly(failed);
        assertThat(overview(2019, List.of(), List.of(failed), Map.of()).rejectedDocuments())
                .containsExactly(failed);
    }

    @Test
    void accountsWithoutAStatementTouchingTheYearAreLeftOut() {
        List<StatementOverview> statements = List.of(
                statement(SAVINGS, d(2024, 12, 1), d(2024, 12, 31), "e".repeat(64), "100.00", "200.00"));

        YearOverview year = overview(2025, statements, List.of(), Map.of());

        assertThat(year.year()).isEqualTo(2025);
        assertThat(year.accounts()).isEmpty();
    }

    @Test
    void theAccountYearCarriesTheAliasWhenOneIsSet() {
        List<StatementOverview> statements = List.of(
                statement(SAVINGS, d(2025, 1, 1), d(2025, 1, 31), "f".repeat(64), "100.00", "200.00"),
                statement(CARD, d(2025, 1, 1), d(2025, 1, 31), "0".repeat(64), "0.00", "10.00"));

        YearOverview year = overview(2025, statements, List.of(),
                Map.of(FactIds.account(SAVINGS), "Main savings"));

        assertThat(accountYear(year, SAVINGS).alias()).contains("Main savings");
        assertThat(accountYear(year, CARD).alias()).isEmpty();
    }

    /** In-memory statement store. */
    private record FakeStatements(List<StatementOverview> overviews) implements StatementQueryPort {
        @Override
        public List<StatementOverview> findOverviews() {
            return overviews;
        }

        @Override
        public List<io.github.gerarc.arqueo.domain.statement.model.Statement> findBySha256(String sha256) {
            return List.of();
        }
    }

    /** In-memory document store with the rejected documents only. */
    private record FakeDocuments(List<DocumentOverview> rejected) implements DocumentQueryPort {
        @Override
        public List<DocumentOverview> findRejected() {
            return rejected;
        }
    }

    /** In-memory alias store. */
    private record FakeAccounts(Map<UUID, String> aliases) implements AccountQueryPort {
        @Override
        public Map<UUID, String> findAliases() {
            return aliases;
        }

        @Override
        public Map<UUID, UUID> findLinks() {
            return Map.of();
        }

        @Override
        public Optional<AccountSummary> findAccount(UUID accountId) {
            return Optional.empty();
        }
    }
}
