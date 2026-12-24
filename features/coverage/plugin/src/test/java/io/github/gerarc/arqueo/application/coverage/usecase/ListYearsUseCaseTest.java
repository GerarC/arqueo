package io.github.gerarc.arqueo.application.coverage.usecase;

import io.github.gerarc.arqueo.application.coverage.usecase.ListYearsUseCaseTest.Fakes.FakeAccounts;
import io.github.gerarc.arqueo.application.coverage.usecase.ListYearsUseCaseTest.Fakes.FakeStatements;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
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

class ListYearsUseCaseTest {

    private static final Account BANK_SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
    private static final Account CARD =
            Account.identify(new Institution("example-card"), AccountKind.CREDIT_CARD, "900033334444");

    private static LocalDate d(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }

    private static StatementOverview statement(Account account, LocalDate from, LocalDate to, String sha) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser",
                account, new StatementPeriod(from, to),
                Optional.of(new SourcedMoney(Money.of("100.00", "COP"), new SourceRef(sha, 1, 1))),
                new SourcedMoney(Money.of("120.00", "COP"), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    private static AccountSummary summary(Account account, Optional<String> alias) {
        return new AccountSummary(account.id(), account, alias);
    }

    @Test
    void yearsAreListedNewestFirstAndAccountsAreSeparatedPerYear() {
        ListYearsUseCase useCase = new ListYearsUseCase(
                new FakeStatements(List.of(
                        statement(BANK_SAVINGS, d(2024, 12, 15), d(2025, 1, 14), "1".repeat(64)),
                        statement(CARD, d(2025, 3, 1), d(2025, 3, 31), "2".repeat(64))))::findOverviews,
                new FakeAccounts(Map.of())::findAliases, new FakeAccounts(Map.of())::findLinks);

        List<YearEntry> years = useCase.listYears();

        assertThat(years).extracting(YearEntry::year).containsExactly(2025, 2024);
        assertThat(years.get(0).accounts()).containsExactly(
                summary(BANK_SAVINGS, Optional.empty()), summary(CARD, Optional.empty()));
        assertThat(years.get(1).accounts()).containsExactly(summary(BANK_SAVINGS, Optional.empty()));
    }

    @Test
    void anAccountIsListedOnlyInTheYearsThatOneOfItsStatementsTouches() {
        ListYearsUseCase useCase = new ListYearsUseCase(
                new FakeStatements(List.of(statement(CARD, d(2025, 3, 1), d(2025, 3, 31), "3".repeat(64))))::findOverviews,
                new FakeAccounts(Map.of())::findAliases, new FakeAccounts(Map.of())::findLinks);

        List<YearEntry> years = useCase.listYears();

        assertThat(years).extracting(YearEntry::year).containsExactly(2025);
        assertThat(years.get(0).accounts()).extracting(AccountSummary::account).containsExactly(CARD);
    }

    @Test
    void aStatementCrossingTheNewYearMakesItsAccountAppearInBothYears() {
        ListYearsUseCase useCase = new ListYearsUseCase(
                new FakeStatements(List.of(
                        statement(BANK_SAVINGS, d(2024, 12, 15), d(2025, 1, 14), "4".repeat(64))))::findOverviews,
                new FakeAccounts(Map.of())::findAliases, new FakeAccounts(Map.of())::findLinks);

        List<YearEntry> years = useCase.listYears();

        assertThat(years).extracting(YearEntry::year).containsExactly(2025, 2024);
        assertThat(years).allSatisfy(entry -> assertThat(entry.accounts()).singleElement()
                .satisfies(summary -> assertThat(summary.account()).isEqualTo(BANK_SAVINGS)));
    }

    @Test
    void accountsInsideOneYearAreOrderedByInstitutionCode() {
        ListYearsUseCase useCase = new ListYearsUseCase(
                new FakeStatements(List.of(
                        statement(CARD, d(2025, 3, 1), d(2025, 3, 31), "5".repeat(64)),
                        statement(BANK_SAVINGS, d(2025, 3, 1), d(2025, 3, 31), "6".repeat(64))))::findOverviews,
                new FakeAccounts(Map.of())::findAliases, new FakeAccounts(Map.of())::findLinks);

        List<YearEntry> years = useCase.listYears();

        assertThat(years.get(0).accounts()).extracting(AccountSummary::account)
                .containsExactly(BANK_SAVINGS, CARD);
    }

    @Test
    void aliasesAreFilledFromTheAccountQueryPort() {
        ListYearsUseCase useCase = new ListYearsUseCase(
                new FakeStatements(List.of(
                        statement(BANK_SAVINGS, d(2025, 3, 1), d(2025, 3, 31), "7".repeat(64)),
                        statement(CARD, d(2025, 3, 1), d(2025, 3, 31), "8".repeat(64))))::findOverviews,
                new FakeAccounts(Map.of(BANK_SAVINGS.id(), "Main savings"))::findAliases, new FakeAccounts(Map.of(BANK_SAVINGS.id(), "Main savings"))::findLinks);

        List<AccountSummary> accounts = useCase.listYears().get(0).accounts();

        assertThat(accounts).containsExactly(
                summary(BANK_SAVINGS, Optional.of("Main savings")), summary(CARD, Optional.empty()));
    }

    @Test
    void noStoredStatementsGivesNoYears() {
        ListYearsUseCase useCase = new ListYearsUseCase(new FakeStatements(List.of())::findOverviews, new FakeAccounts(Map.of())::findAliases, new FakeAccounts(Map.of())::findLinks);

        assertThat(useCase.listYears()).isEmpty();
    }

    /** Test doubles for the ports this use case reads. */
    static final class Fakes {

        private Fakes() {
        }

        static final class FakeStatements implements io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort {
            private final List<StatementOverview> overviews;

            FakeStatements(List<StatementOverview> overviews) {
                this.overviews = List.copyOf(overviews);
            }

            @Override
            public List<StatementOverview> findOverviews() {
                return overviews;
            }

            @Override
            public List<io.github.gerarc.arqueo.domain.statement.model.Statement> findBySha256(String sha256) {
                return List.of();
            }
        }

        static final class FakeAccounts implements io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort {
            private final Map<UUID, String> aliases;

            FakeAccounts(Map<UUID, String> aliases) {
                this.aliases = Map.copyOf(aliases);
            }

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
}
