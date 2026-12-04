package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Immutability and alias handling of the year records (YearEntry, YearOverview, AccountYear). */
class YearModelsTest {

    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
    private static final Currency USD = Currency.getInstance("USD");
    private static final AccountSummary SUMMARY =
            new AccountSummary(FactIds.account(SAVINGS), SAVINGS, Optional.empty());

    @Test
    void yearEntryKeepsACopyOfItsAccountsSoLaterChangesDoNotLeakIn() {
        List<AccountSummary> source = new ArrayList<>(List.of(SUMMARY));
        YearEntry entry = new YearEntry(2025, source);

        source.clear();

        assertThat(entry.accounts()).containsExactly(SUMMARY);
    }

    @Test
    void yearEntryListIsReadOnly() {
        YearEntry entry = new YearEntry(2025, List.of(SUMMARY));

        assertThatThrownBy(() -> entry.accounts().add(SUMMARY))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void yearOverviewKeepsCopiesOfItsListsAndTheyAreReadOnly() {
        List<AccountYear> accounts = new ArrayList<>();
        YearOverview overview = new YearOverview(2025, accounts, List.of());

        accounts.add(accountYear(Optional.empty()));

        assertThat(overview.accounts()).isEmpty();
        assertThatThrownBy(() -> overview.rejectedDocuments().add(null))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void anAccountYearWithoutAliasIsAccepted() {
        AccountYear year = accountYear(Optional.empty());

        assertThat(year.alias()).isEmpty();
    }

    @Test
    void anAccountYearCarriesItsAlias() {
        assertThat(accountYear(Optional.of("Main savings")).alias()).contains("Main savings");
    }

    @Test
    void anAccountYearRequiresAnAliasOptionalNotNull() {
        assertThatThrownBy(() -> accountYear(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("alias");
    }

    @Test
    void anAccountYearKeepsCopiesOfItsListsAndTheyAreReadOnly() {
        List<DateRange> covered = new ArrayList<>(List.of(new DateRange(LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31))));
        AccountYear year = new AccountYear(FactIds.account(SAVINGS), SAVINGS, USD, Optional.empty(), List.of(),
                covered, List.of(), List.of(), false);

        covered.clear();

        assertThat(year.covered()).hasSize(1);
        assertThatThrownBy(() -> year.gaps().add(null)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void anAccountYearKeepsItsCurrencySoEachLedgerOfTheAccountIsItsOwn() {
        AccountYear year = accountYear(Optional.empty());

        assertThat(year.currency()).isEqualTo(USD);
        assertThat(year.account()).isEqualTo(SAVINGS);
    }

    private static AccountYear accountYear(Optional<String> alias) {
        return new AccountYear(FactIds.account(SAVINGS), SAVINGS, USD, alias, List.of(), List.of(), List.of(),
                List.of(), false);
    }
}
