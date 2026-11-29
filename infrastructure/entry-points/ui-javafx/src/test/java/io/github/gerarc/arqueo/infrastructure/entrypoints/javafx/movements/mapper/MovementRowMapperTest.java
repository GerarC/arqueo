package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementsVm;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Invented movements: made-up descriptions, amounts and document hashes. */
class MovementRowMapperTest {

    private static final Messages MESSAGES = new Messages(SupportedLanguage.ENGLISH);
    private static final DisplayFormats FORMATS = new DisplayFormats(Locale.US);
    private static final MovementRowMapper MAPPER = new MovementRowMapper(MESSAGES, FORMATS);
    private static final String SHA = "0123456789abcdef".repeat(4);
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-4000-8000-000000000401");
    private static final UUID MOVEMENT = UUID.fromString("00000000-0000-4000-8000-000000000402");

    @Test
    void rowShowsDateAmountAndDescriptionFormatted() {
        MovementView view = movement(LocalDate.of(2025, 3, 14), Money.of("-125000.50", "COP"),
                Optional.of(Money.of("875000.25", "COP")), List.of(new SourceRef(SHA, 2, 17)));

        MovementRowVm row = map(view, Map.of()).rows().get(0);

        assertThat(row.movementId()).isEqualTo(MOVEMENT);
        assertThat(row.accountId()).isEqualTo(ACCOUNT);
        assertThat(row.date()).isEqualTo(LocalDate.of(2025, 3, 14));
        assertThat(row.amount()).isEqualByComparingTo("-125000.50");
        assertThat(row.amountText()).isEqualTo(FORMATS.money(Money.of("-125000.50", "COP")));
        assertThat(row.amountText()).contains("125,000.50");
        assertThat(row.description()).isEqualTo("Synthetic purchase");
    }

    @Test
    void balanceIsShownFormattedWhenThePrintedStatementHasOne() {
        MovementView view = movement(LocalDate.of(2025, 3, 14), Money.of("1500.00", "COP"),
                Optional.of(Money.of("875000.25", "COP")), List.of(new SourceRef(SHA, 1, 8)));

        MovementRowVm row = map(view, Map.of()).rows().get(0);

        assertThat(row.balanceText()).isEqualTo(FORMATS.money(Money.of("875000.25", "COP")));
    }

    @Test
    void balanceTextIsBlankWhenTheStatementPrintedNoBalanceForTheRow() {
        MovementView view = movement(LocalDate.of(2025, 3, 14), Money.of("1500.00", "COP"), Optional.empty(),
                List.of(new SourceRef(SHA, 1, 8)));

        assertThat(map(view, Map.of()).rows().get(0).balanceText()).isEmpty();
    }

    @Test
    void sourceTextShowsTheShortHashPageAndLine() {
        MovementView view = movement(LocalDate.of(2025, 3, 14), Money.of("1500.00", "COP"), Optional.empty(),
                List.of(new SourceRef(SHA, 3, 21)));

        MovementRowVm row = map(view, Map.of()).rows().get(0);

        assertThat(row.sourceText()).isEqualTo("01234567 · p3 · l21");
        assertThat(row.sourceText()).isEqualTo(MESSAGES.get("source.text", "01234567", "3", "21"));
    }

    @Test
    void sourceTooltipNamesTheFullHashPageAndLineWithoutOthers() {
        MovementView view = movement(LocalDate.of(2025, 3, 14), Money.of("1500.00", "COP"), Optional.empty(),
                List.of(new SourceRef(SHA, 3, 21)));

        String tooltip = map(view, Map.of()).rows().get(0).sourceTooltip();

        assertThat(tooltip).isEqualTo(MESSAGES.get("source.tooltip", SHA, "3", "21"));
        assertThat(tooltip).doesNotContain(MESSAGES.get("source.tooltip.others", "1"));
    }

    @Test
    void sourceTooltipCountsTheOtherDocumentsThatHoldTheSameMovement() {
        String otherSha = "f".repeat(64);
        MovementView view = movement(LocalDate.of(2025, 3, 14), Money.of("1500.00", "COP"), Optional.empty(),
                List.of(new SourceRef(SHA, 1, 8), new SourceRef(otherSha, 2, 9), new SourceRef(otherSha, 4, 10)));

        MovementRowVm row = map(view, Map.of()).rows().get(0);

        assertThat(row.sourceTooltip()).startsWith(MESSAGES.get("source.tooltip", SHA, "1", "8"));
        assertThat(row.sourceTooltip()).endsWith(MESSAGES.get("source.tooltip.others", "2"));
        assertThat(row.sourceText()).isEqualTo("01234567 · p1 · l8");
    }

    @Test
    void copyValueHoldsTheFullHashPageAndLineOfThePrimarySource() {
        MovementView view = movement(LocalDate.of(2025, 3, 14), Money.of("1500.00", "COP"), Optional.empty(),
                List.of(new SourceRef(SHA, 5, 12)));

        assertThat(map(view, Map.of()).rows().get(0).sourceCopyValue()).isEqualTo(SHA + " 5 12");
    }

    @Test
    void accountLabelComesFromTheAccountRefsSoCombinedRowsNameTheirAccount() {
        MovementView view = movement(LocalDate.of(2025, 3, 14), Money.of("1500.00", "COP"), Optional.empty(),
                List.of(new SourceRef(SHA, 1, 8)));
        Map<UUID, AccountRef> accounts = Map.of(ACCOUNT, new AccountRef(ACCOUNT, "Holiday fund", "Holiday fund (x)"));

        assertThat(map(view, accounts).rows().get(0).accountLabel()).isEqualTo("Holiday fund");
    }

    @Test
    void accountLabelIsBlankWhenTheAccountIsNotKnownToTheScreen() {
        MovementView view = movement(LocalDate.of(2025, 3, 14), Money.of("1500.00", "COP"), Optional.empty(),
                List.of(new SourceRef(SHA, 1, 8)));

        assertThat(map(view, Map.of()).rows().get(0).accountLabel()).isEmpty();
    }

    @Test
    void listCarriesYearTruncationAndTheRowCountText() {
        MovementView first = movement(LocalDate.of(2025, 1, 2), Money.of("10.00", "COP"), Optional.empty(),
                List.of(new SourceRef(SHA, 1, 8)));
        MovementView second = movement(LocalDate.of(2025, 1, 3), Money.of("-20.00", "COP"), Optional.empty(),
                List.of(new SourceRef(SHA, 1, 9)));

        MovementsVm vm = MAPPER.map(2025, new MovementList(List.of(first, second), true), Map.of());

        assertThat(vm.year()).isEqualTo(2025);
        assertThat(vm.truncated()).isTrue();
        assertThat(vm.rows()).extracting(MovementRowVm::date)
                .containsExactly(LocalDate.of(2025, 1, 2), LocalDate.of(2025, 1, 3));
        assertThat(vm.rowCountText()).isEqualTo(MESSAGES.get("movements.count", "2"));
    }

    @Test
    void notTruncatedListSaysSo() {
        MovementsVm vm = MAPPER.map(2025, new MovementList(List.of(), false), Map.of());

        assertThat(vm.truncated()).isFalse();
        assertThat(vm.rows()).isEmpty();
        assertThat(vm.rowCountText()).isEqualTo(MESSAGES.get("movements.count", "0"));
    }

    private static MovementsVm map(MovementView view, Map<UUID, AccountRef> accounts) {
        return MAPPER.map(2025, new MovementList(List.of(view), false), accounts);
    }

    private static MovementView movement(LocalDate date, Money amount, Optional<Money> balance,
            List<SourceRef> sources) {
        return new MovementView(MOVEMENT, ACCOUNT, date, amount, "Synthetic purchase", balance, sources);
    }
}
