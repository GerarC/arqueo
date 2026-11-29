package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.domain.coverage.model.BalanceBreak;
import io.github.gerarc.arqueo.domain.coverage.model.CoveredDocument;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.coverage.model.YearOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.AccountCardVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.BadgeVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.RejectedGroupVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.YearOverviewVm;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Invented data: made-up institutions, numbers, dates and amounts. The clock is fixed in late 2026. */
class YearOverviewMapperTest {

    private static final Clock NOW = Clock.fixed(Instant.parse("2026-11-28T12:00:00Z"), ZoneOffset.UTC);
    private static final Messages MESSAGES = new Messages(SupportedLanguage.ENGLISH);
    private static final DisplayFormats FORMATS = new DisplayFormats(java.util.Locale.US);
    private static final EnumLabels LABELS = new EnumLabels(MESSAGES);
    private static final YearOverviewMapper MAPPER = new YearOverviewMapper(MESSAGES, FORMATS, LABELS,
            new CodeMessages(MESSAGES), new AccountLabelMapper(MESSAGES, LABELS), NOW);

    private static final Account SAVINGS = Account.identify(new Institution("bancolombia"), AccountKind.SAVINGS,
            "1100220033004444");
    private static final Account OTHER = Account.identify(new Institution("nu"), AccountKind.SAVINGS,
            "5500660077008888");
    private static final UUID SAVINGS_ID = UUID.fromString("00000000-0000-4000-8000-000000000301");
    private static final UUID OTHER_ID = UUID.fromString("00000000-0000-4000-8000-000000000302");
    private static final Currency COP = Currency.getInstance("COP");
    private static final Currency USD = Currency.getInstance("USD");

    @Test
    void titleNamesTheYear() {
        YearOverviewVm vm = MAPPER.map(overview(2025, List.of(), List.of()));

        assertThat(vm.title()).isEqualTo(MESSAGES.get("overview.year.title", "2025"));
        assertThat(vm.year()).isEqualTo(2025);
    }

    @Test
    void cardHasOneBadgePerReconciliationStatusPresentWithItsToneAndCount() {
        AccountYear account = account(SAVINGS_ID, SAVINGS, Optional.empty(),
                List.of(statement(ReconciliationStatus.RECONCILED, 1), statement(ReconciliationStatus.RECONCILED, 2),
                        statement(ReconciliationStatus.UNVERIFIABLE, 3)),
                List.of(), List.of(), List.of(), true);

        AccountCardVm card = MAPPER.map(overview(2025, List.of(account), List.of())).cards().get(0);

        assertThat(card.statementBadges()).containsExactly(
                new BadgeVm(MESSAGES.get("overview.statement.badge",
                        LABELS.reconciliation(ReconciliationStatus.RECONCILED), "2"), Tone.SUCCESS),
                new BadgeVm(MESSAGES.get("overview.statement.badge",
                        LABELS.reconciliation(ReconciliationStatus.UNVERIFIABLE), "1"), Tone.WARNING));
    }

    @Test
    void notReconciledStatementGetsTheDangerTone() {
        AccountYear account = account(SAVINGS_ID, SAVINGS, Optional.empty(),
                List.of(statement(ReconciliationStatus.NOT_RECONCILED, 1)), List.of(), List.of(), List.of(), true);

        BadgeVm badge = MAPPER.map(overview(2025, List.of(account), List.of())).cards().get(0)
                .statementBadges().get(0);

        assertThat(badge.tone()).isEqualTo(Tone.DANGER);
    }

    @Test
    void cardTitleIsTheAliasWhenThereIsOneAndTheAccountNameOtherwise() {
        AccountYear named = account(SAVINGS_ID, SAVINGS, Optional.of("Holiday fund"), List.of(), List.of(),
                List.of(), List.of(), true);
        AccountYear unnamed = account(OTHER_ID, OTHER, Optional.empty(), List.of(), List.of(), List.of(), List.of(),
                true);

        List<AccountCardVm> cards = MAPPER.map(overview(2025, List.of(named, unnamed), List.of())).cards();

        assertThat(cards.get(0).title()).isEqualTo("Holiday fund");
        assertThat(cards.get(0).tooltip()).contains("Holiday fund").contains("****4444");
        assertThat(cards.get(1).title()).isEqualTo(LABELS.account(OTHER));
        assertThat(cards.get(0).accountId()).isEqualTo(SAVINGS_ID);
    }

    @Test
    void statementCountTextCountsAllStatementsOfTheAccount() {
        AccountYear account = account(SAVINGS_ID, SAVINGS, Optional.empty(),
                List.of(statement(ReconciliationStatus.RECONCILED, 1), statement(ReconciliationStatus.RECONCILED, 2)),
                List.of(), List.of(), List.of(), true);

        AccountCardVm card = MAPPER.map(overview(2025, List.of(account), List.of())).cards().get(0);

        assertThat(card.statementCount()).isEqualTo(MESSAGES.get("overview.account.statements", "2"));
    }

    @Test
    void coveredAndGapRangesAreShownWithFormattedDates() {
        AccountYear account = account(SAVINGS_ID, SAVINGS, Optional.empty(), List.of(),
                List.of(new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 6, 30))),
                List.of(new DateRange(LocalDate.of(2025, 7, 1), LocalDate.of(2025, 8, 31))),
                List.of(), true);

        AccountCardVm card = MAPPER.map(overview(2025, List.of(account), List.of())).cards().get(0);

        assertThat(card.covered()).containsExactly(MESSAGES.get("overview.range",
                FORMATS.date(LocalDate.of(2025, 1, 1)), FORMATS.date(LocalDate.of(2025, 6, 30))));
        assertThat(card.gaps()).containsExactly(MESSAGES.get("overview.range",
                FORMATS.date(LocalDate.of(2025, 7, 1)), FORMATS.date(LocalDate.of(2025, 8, 31))));
    }

    @Test
    void balanceBreakShowsOnlyTheTwoDatesNotTheAmounts() {
        BalanceBreak breakPoint = new BalanceBreak(UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.of(2025, 6, 30), LocalDate.of(2025, 7, 2),
                Money.of("123456.78", "COP"), Money.of("99999.99", "COP"));
        AccountYear account = account(SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(), List.of(),
                List.of(breakPoint), true);

        String text = MAPPER.map(overview(2025, List.of(account), List.of())).cards().get(0).balanceBreaks().get(0);

        assertThat(text).isEqualTo(MESSAGES.get("overview.balanceBreak.item",
                FORMATS.date(LocalDate.of(2025, 6, 30)), FORMATS.date(LocalDate.of(2025, 7, 2))));
        assertThat(text).doesNotContain("123,456.78").doesNotContain("99,999.99");
    }

    @Test
    void yearEndWarningAppearsForAPastYearThatDoesNotCoverItsLastDay() {
        AccountYear account = account(SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(), List.of(),
                List.of(), false);

        Optional<String> warning = MAPPER.map(overview(2025, List.of(account), List.of())).cards().get(0)
                .yearEndWarning();

        assertThat(warning).contains(MESSAGES.get("overview.account.noYearEnd", "2025"));
    }

    @Test
    void yearEndWarningIsNotShownWhenTheLastDayIsCovered() {
        AccountYear account = account(SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(), List.of(),
                List.of(), true);

        assertThat(MAPPER.map(overview(2025, List.of(account), List.of())).cards().get(0).yearEndWarning()).isEmpty();
    }

    @Test
    void yearEndWarningIsNotShownForTheCurrentYearWhoseLastDayHasNotHappened() {
        AccountYear account = account(SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(), List.of(),
                List.of(), false);

        assertThat(MAPPER.map(overview(2026, List.of(account), List.of())).cards().get(0).yearEndWarning()).isEmpty();
    }

    @Test
    void yearEndWarningIsNotShownForAFutureYear() {
        AccountYear account = account(SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(), List.of(),
                List.of(), false);

        assertThat(MAPPER.map(overview(2027, List.of(account), List.of())).cards().get(0).yearEndWarning()).isEmpty();
    }

    @Test
    void rejectedDocumentsWithTheSameStatusAndReasonAreGroupedWithTheirCount() {
        List<DocumentOverview> rejected = List.of(
                rejection(DocumentStatus.FAILED, "import.notReconciled", Map.of("check", "RUNNING_BALANCE")),
                rejection(DocumentStatus.FAILED, "import.notReconciled", Map.of("check", "RUNNING_BALANCE")),
                rejection(DocumentStatus.UNSUPPORTED, "statement.unsupported", Map.of()));

        List<RejectedGroupVm> groups = MAPPER.map(overview(2025, List.of(), rejected)).rejected();

        assertThat(groups).hasSize(2);
        assertThat(groups.get(0).status()).isEqualTo(new BadgeVm(LABELS.documentStatus(DocumentStatus.FAILED),
                Tone.DANGER));
        assertThat(groups.get(0).reason()).isEqualTo(MESSAGES.get("code.import.notReconciled"));
        assertThat(groups.get(0).countText()).isEqualTo(MESSAGES.get("overview.rejected.group", "2"));
        assertThat(groups.get(1).status().tone()).isEqualTo(Tone.WARNING);
        assertThat(groups.get(1).countText()).isEqualTo(MESSAGES.get("overview.rejected.group", "1"));
    }

    @Test
    void rejectedReasonIsTranslatedThroughTheCodeMessages() {
        List<RejectedGroupVm> groups = MAPPER.map(overview(2025, List.of(), List.of(
                rejection(DocumentStatus.FAILED, "made.up.SOMETHING", Map.of())))).rejected();

        assertThat(groups.get(0).reason()).contains("made.up.SOMETHING");
    }

    @Test
    void overviewWithNothingToShowIsEmpty() {
        YearOverviewVm vm = MAPPER.map(overview(2025, List.of(), List.of()));

        assertThat(vm.isEmpty()).isTrue();
        assertThat(vm.cards()).isEmpty();
        assertThat(vm.rejected()).isEmpty();
    }

    @Test
    void cardsKeepTheOrderOfTheDomainOverview() {
        AccountYear first = account(OTHER_ID, OTHER, Optional.empty(), List.of(), List.of(), List.of(), List.of(),
                true);
        AccountYear second = account(SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(), List.of(),
                List.of(), true);

        List<AccountCardVm> cards = MAPPER.map(overview(2025, List.of(first, second), List.of())).cards();

        assertThat(cards).extracting(AccountCardVm::accountId).containsExactly(OTHER_ID, SAVINGS_ID);
    }

    @Test
    void limitedToAnInstitutionOnlyItsAccountsGetCards() {
        AccountYear mine = account(SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(), List.of(), List.of(),
                true);
        AccountYear theirs = account(OTHER_ID, OTHER, Optional.empty(), List.of(), List.of(), List.of(), List.of(),
                true);

        YearOverviewVm vm = MAPPER.map(overview(2025, List.of(mine, theirs), List.of()), Optional.of("nu"));

        assertThat(vm.cards()).extracting(AccountCardVm::accountId).containsExactly(OTHER_ID);
    }

    @Test
    void limitedToAnInstitutionTheTitleNamesYearAndInstitutionAndRejectedDocumentsAreHidden() {
        List<DocumentOverview> rejected = List.of(rejection(DocumentStatus.FAILED, "made.up.SOMETHING", Map.of()));

        YearOverviewVm limited = MAPPER.map(overview(2025, List.of(), rejected), Optional.of("bancolombia"));
        YearOverviewVm whole = MAPPER.map(overview(2025, List.of(), rejected), Optional.empty());

        assertThat(limited.title()).isEqualTo(MESSAGES.get("overview.entity.title", "2025",
                LABELS.institution("bancolombia")));
        assertThat(limited.rejected()).isEmpty();
        assertThat(whole.title()).isEqualTo(MESSAGES.get("overview.year.title", "2025"));
        assertThat(whole.rejected()).hasSize(1);
    }

    @Test
    void noInstitutionGivenIsTheSameAsTheUnfilteredOverview() {
        AccountYear mine = account(SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(), List.of(), List.of(),
                true);
        YearOverview overview = overview(2025, List.of(mine), List.of());

        assertThat(MAPPER.map(overview, Optional.empty())).isEqualTo(MAPPER.map(overview));
    }


    @Test
    void anAccountWithPesosAndDollarsGivesTwoCardsTitledWithTheirCurrency() {
        AccountYear pesos = accountIn(COP, SAVINGS_ID, SAVINGS, Optional.empty(),
                List.of(statement(ReconciliationStatus.RECONCILED, 1)), List.of(), List.of(), List.of(), true);
        AccountYear dollars = accountIn(USD, SAVINGS_ID, SAVINGS, Optional.empty(),
                List.of(statement(ReconciliationStatus.RECONCILED, 2)), List.of(), List.of(), List.of(), true);

        List<AccountCardVm> cards = MAPPER.map(overview(2025, List.of(pesos, dollars), List.of())).cards();

        assertThat(cards).extracting(AccountCardVm::title).containsExactly(
                MESSAGES.get("account.ledger.title", LABELS.account(SAVINGS), "COP"),
                MESSAGES.get("account.ledger.title", LABELS.account(SAVINGS), "USD"));
        assertThat(cards).extracting(AccountCardVm::accountId).containsExactly(SAVINGS_ID, SAVINGS_ID);
    }

    @Test
    void theAliasIsKeptInTheTitleOfEachCurrencyCard() {
        AccountYear pesos = accountIn(COP, SAVINGS_ID, SAVINGS, Optional.of("Holiday fund"), List.of(), List.of(),
                List.of(), List.of(), true);
        AccountYear dollars = accountIn(USD, SAVINGS_ID, SAVINGS, Optional.of("Holiday fund"), List.of(), List.of(),
                List.of(), List.of(), true);

        List<AccountCardVm> cards = MAPPER.map(overview(2025, List.of(pesos, dollars), List.of())).cards();

        assertThat(cards).extracting(AccountCardVm::title)
                .containsExactly("Holiday fund (COP)", "Holiday fund (USD)");
    }

    @Test
    void anAccountWithOneCurrencyKeepsThePlainTitle() {
        AccountYear pesos = accountIn(COP, SAVINGS_ID, SAVINGS, Optional.of("Holiday fund"), List.of(), List.of(),
                List.of(), List.of(), true);

        List<AccountCardVm> cards = MAPPER.map(overview(2025, List.of(pesos), List.of())).cards();

        assertThat(cards).singleElement().satisfies(card -> assertThat(card.title()).isEqualTo("Holiday fund"));
    }

    @Test
    void eachCurrencyCardShowsItsOwnGapsAndNoneOfTheOther() {
        DateRange gap = new DateRange(LocalDate.of(2025, 3, 1), LocalDate.of(2025, 3, 10));
        AccountYear pesos = accountIn(COP, SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(), List.of(),
                List.of(), true);
        AccountYear dollars = accountIn(USD, SAVINGS_ID, SAVINGS, Optional.empty(), List.of(), List.of(),
                List.of(gap), List.of(), true);

        List<AccountCardVm> cards = MAPPER.map(overview(2025, List.of(pesos, dollars), List.of())).cards();

        assertThat(cards.get(0).gaps()).isEmpty();
        assertThat(cards.get(1).gaps()).containsExactly(MESSAGES.get("overview.range",
                FORMATS.date(LocalDate.of(2025, 3, 1)), FORMATS.date(LocalDate.of(2025, 3, 10))));
    }

    private static YearOverview overview(int year, List<AccountYear> accounts, List<DocumentOverview> rejected) {
        return new YearOverview(year, accounts, rejected);
    }

    private static AccountYear account(UUID id, Account account, Optional<String> alias,
            List<CoveredDocument> statements, List<DateRange> covered, List<DateRange> gaps,
            List<BalanceBreak> breaks, boolean coversYearEnd) {
        return accountIn(COP, id, account, alias, statements, covered, gaps, breaks, coversYearEnd);
    }

    /** One ledger of the account in the given currency. */
    private static AccountYear accountIn(Currency currency, UUID id, Account account, Optional<String> alias,
            List<CoveredDocument> statements, List<DateRange> covered, List<DateRange> gaps,
            List<BalanceBreak> breaks, boolean coversYearEnd) {
        return new AccountYear(id, account, currency, alias, statements, covered, gaps, breaks, coversYearEnd);
    }

    /** A statement with an invented identifier and a one-day period in 2025. */
    private static CoveredDocument statement(ReconciliationStatus status, int day) {
        return new CoveredDocument(UUID.randomUUID(), "a".repeat(64), "synthetic-parser",
                new StatementPeriod(LocalDate.of(2025, 1, day), LocalDate.of(2025, 1, day)), status);
    }

    private static DocumentOverview rejection(DocumentStatus status, String code, Map<String, String> params) {
        return new DocumentOverview(UUID.randomUUID(), "b".repeat(64), status, code, params);
    }
}
