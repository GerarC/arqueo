package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.mapper;

import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.domain.coverage.model.BalanceBreak;
import io.github.gerarc.arqueo.domain.coverage.model.CoveredDocument;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented data: a made-up card (last four digits 1234), a made-up hash and dates in late 2026. */
class DocumentsMapperTest {

    private static final Messages MESSAGES = new Messages(SupportedLanguage.ENGLISH);
    private static final DisplayFormats FORMATS = new DisplayFormats(Locale.US);
    private static final EnumLabels LABELS = new EnumLabels(MESSAGES, () -> Map.of(
            "nu-card", format(AccountKind.CREDIT_CARD), "nu-account", format(AccountKind.SAVINGS)));
    private static final DocumentsMapper MAPPER = new DocumentsMapper(MESSAGES, FORMATS, LABELS);

    private static final Account CARD = Account.identifyByLast4(new Institution("nu"), AccountKind.CREDIT_CARD,
            "1234");
    private static final Currency COP = Currency.getInstance("COP");
    private static final Currency USD = Currency.getInstance("USD");
    private static final String SHA = "d".repeat(64);
    private static final StatementPeriod OCTOBER =
            new StatementPeriod(LocalDate.of(2026, 9, 23), LocalDate.of(2026, 10, 28));

    private static ParserFormat format(AccountKind kind) {
        return new ParserFormat(new Institution("nu"), "Nu", "Nu", kind);
    }

    private static CoveredDocument document(String parserId) {
        return new CoveredDocument(UUID.fromString("00000000-0000-4000-8000-000000000501"), SHA, parserId, OCTOBER,
                ReconciliationStatus.RECONCILED);
    }

    /** A ledger of the card in one currency. */
    private static AccountYear ledger(Currency currency, List<CoveredDocument> documents, List<DateRange> gaps,
            List<BalanceBreak> breaks) {
        return new AccountYear(UUID.fromString("00000000-0000-4000-8000-000000000502"), CARD, currency,
                Optional.empty(), documents, List.of(), gaps, breaks, false);
    }

    /** The card with statements in pesos only (the single-currency layout). */
    private static List<AccountYear> yearWith(CoveredDocument... documents) {
        return List.of(ledger(COP, List.of(documents), List.of(), List.of()));
    }

    private static DateRange gap() {
        return new DateRange(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 5));
    }

    private static BalanceBreak balanceBreak() {
        return new BalanceBreak(UUID.fromString("00000000-0000-4000-8000-000000000601"),
                UUID.fromString("00000000-0000-4000-8000-000000000602"),
                LocalDate.of(2026, 9, 30), LocalDate.of(2026, 10, 2),
                Money.of("-1000.00", "USD"), Money.of("-900.00", "USD"));
    }

    @Test
    void aNuCardStatementIsNamedAsANuCreditCardAndNotAsAnUnknownParser() {
        DocumentsVm vm = MAPPER.map(yearWith(document("nu-card")));

        DocumentRowVm row = vm.rows().get(0);
        assertThat(row.parserText()).isEqualTo("Nu credit card");
        assertThat(row.parserText()).isNotEqualTo(MESSAGES.get("parser.unknown", "nu-card"));
    }

    @Test
    void theNuCardLabelIsDifferentFromTheNuAccountLabel() {
        DocumentsVm card = MAPPER.map(yearWith(document("nu-card")));
        DocumentsVm account = MAPPER.map(yearWith(document("nu-account")));

        assertThat(card.rows().get(0).parserText()).isNotEqualTo(account.rows().get(0).parserText());
        assertThat(account.rows().get(0).parserText()).isEqualTo("Nu savings account");
    }

    @Test
    void theNuCardLabelIsTranslatedToSpanish() {
        Messages spanish = new Messages(SupportedLanguage.SPANISH);

        assertThat(spanish.get("parser.format.creditCard", "Nu")).isEqualTo("Tarjeta de crédito Nu");
    }

    @Test
    void aCardRowShowsItsPeriodReconciliationAndHashPrefix() {
        DocumentRowVm row = MAPPER.map(yearWith(document("nu-card"))).rows().get(0);

        assertThat(row.from()).isEqualTo(LocalDate.of(2026, 9, 23));
        assertThat(row.periodText()).isEqualTo(MESSAGES.get("documents.period",
                FORMATS.date(LocalDate.of(2026, 9, 23)), FORMATS.date(LocalDate.of(2026, 10, 28))));
        assertThat(row.statusText()).isEqualTo(LABELS.reconciliation(ReconciliationStatus.RECONCILED));
        assertThat(row.sha()).isEqualTo(SHA);
        assertThat(row.shaPrefix()).isEqualTo(SHA.substring(0, 8));
    }

    @Test
    void aParserThisScreenDoesNotKnowIsShownAsItsRawIdWithoutFailing() {
        DocumentsVm vm = MAPPER.map(yearWith(document("future-card-parser")));

        assertThat(vm.rows().get(0).parserText()).isEqualTo("future-card-parser");
    }

    @Test
    void anAccountWithoutStatementsInTheYearHasAnEmptyDocumentsTab() {
        DocumentsVm vm = MAPPER.none();

        assertThat(vm.rows()).isEmpty();
        assertThat(vm.gaps()).isEmpty();
        assertThat(vm.balanceBreaks()).isEmpty();
    }

    @Test
    void withOneCurrencyTheRowsGapsAndBreaksAreNotTaggedWithACurrency() {
        DocumentsVm vm = MAPPER.map(List.of(ledger(COP, List.of(document("nu-card")), List.of(gap()),
                List.of(balanceBreak()))));

        assertThat(vm.rows().get(0).periodText()).isEqualTo(MESSAGES.get("documents.period",
                FORMATS.date(LocalDate.of(2026, 9, 23)), FORMATS.date(LocalDate.of(2026, 10, 28))));
        assertThat(vm.gaps()).containsExactly(MESSAGES.get("overview.range",
                FORMATS.date(LocalDate.of(2026, 10, 1)), FORMATS.date(LocalDate.of(2026, 10, 5))));
        assertThat(vm.balanceBreaks()).singleElement().satisfies(text -> assertThat(text)
                .isEqualTo(MESSAGES.get("overview.balanceBreak.item",
                        FORMATS.date(LocalDate.of(2026, 9, 30)), FORMATS.date(LocalDate.of(2026, 10, 2)))));
    }

    @Test
    void withSeveralCurrenciesEveryRowGapAndBreakCarriesItsCurrencyCode() {
        DocumentsVm vm = MAPPER.map(List.of(
                ledger(COP, List.of(document("nu-card")), List.of(), List.of()),
                ledger(USD, List.of(document("nu-card")), List.of(gap()), List.of(balanceBreak()))));

        String period = MESSAGES.get("documents.period",
                FORMATS.date(LocalDate.of(2026, 9, 23)), FORMATS.date(LocalDate.of(2026, 10, 28)));
        assertThat(vm.rows()).extracting(DocumentRowVm::periodText).containsExactly(
                MESSAGES.get("account.ledger.title", period, "COP"),
                MESSAGES.get("account.ledger.title", period, "USD"));
        assertThat(vm.gaps()).containsExactly(MESSAGES.get("documents.note.currency", "USD",
                MESSAGES.get("overview.range", FORMATS.date(LocalDate.of(2026, 10, 1)),
                        FORMATS.date(LocalDate.of(2026, 10, 5)))));
        assertThat(vm.balanceBreaks()).singleElement().satisfies(text -> assertThat(text)
                .startsWith("USD: "));
    }

    @Test
    void aCurrencyWithoutRowsOrNotesAddsNothingToTheTab() {
        DocumentsVm vm = MAPPER.map(List.of(
                ledger(COP, List.of(document("nu-card")), List.of(), List.of()),
                ledger(USD, List.of(), List.of(), List.of())));

        assertThat(vm.rows()).hasSize(1);
        assertThat(vm.gaps()).isEmpty();
        assertThat(vm.balanceBreaks()).isEmpty();
    }
}
