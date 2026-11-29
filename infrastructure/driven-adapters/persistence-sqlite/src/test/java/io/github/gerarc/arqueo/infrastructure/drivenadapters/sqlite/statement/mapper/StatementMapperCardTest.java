package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.mapper;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.SourceDocument;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.AccountRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.FigureRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.MovementRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.MovementSourceRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementHeadRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementRows;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.TransactionRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.FigureNames;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.StatementKinds;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Invented data: a made-up bank, card digits and amounts. Card figures are stored as CARD_&lt;FIGURE&gt; (ADR 0024). */
class StatementMapperCardTest {

    private static final String SHA = sha256Of("synthetic card statement for the mapper");
    private static final String PARSER_ID = "nu-card";
    private static final Instant AT = Instant.parse("2026-11-01T12:00:00Z");
    private static final Account CARD = Account.identifyByLast4(
            new Institution("nu"), AccountKind.CREDIT_CARD, "1234");
    private static final StatementPeriod PERIOD =
            new StatementPeriod(LocalDate.of(2026, 8, 23), LocalDate.of(2026, 10, 28));
    private static final SourceRef CLOSING_SOURCE = new SourceRef(SHA, 1, 24);

    private final StatementMapper mapper = new StatementMapper();

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    private static List<Transaction> movements() {
        return List.of(
                new Transaction(LocalDate.of(2026, 10, 20), cop("-50000.00"), "TIENDA EJEMPLO",
                        TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(), new SourceRef(SHA, 2, 11)),
                new Transaction(LocalDate.of(2026, 10, 22), cop("20000.00"), "Pago",
                        TransactionType.CARD_PAYMENT, Optional.empty(), Optional.empty(), new SourceRef(SHA, 2, 6)));
    }

    private static CardStatement card() {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        figures.put(CardFigure.NEW_CHARGES, new SourcedMoney(cop("50000.00"), new SourceRef(SHA, 1, 9)));
        figures.put(CardFigure.PAYMENTS, new SourcedMoney(cop("-20000.00"), new SourceRef(SHA, 1, 19)));
        figures.put(CardFigure.TOTAL_DEBT, new SourcedMoney(cop("40000.00"), new SourceRef(SHA, 1, 24)));
        return new CardStatement(SHA, CARD, PERIOD, new SourcedMoney(cop("-40000.00"), CLOSING_SOURCE),
                movements(), figures, ReconciliationStatus.RECONCILED);
    }

    private static DocumentImport importOf(CardStatement statement) {
        return new DocumentImport(FactIds.document(SHA), SHA, PARSER_ID,
                List.of(new ImportedStatement(0, statement, MovementKeys.of(statement.transactions()))), List.of(), AT);
    }

    private static FigureRow row(String statementId, String name, String amount, int page, int line) {
        return new FigureRow(FactIds.figure(UUID.fromString(statementId), name).toString(),
                statementId, name, amount, "COP", page, line);
    }

    private static Set<String> names(StatementRows rows) {
        return rows.figures().stream().map(FigureRow::name).collect(Collectors.toSet());
    }

    private static FigureRow figureNamed(StatementRows rows, String name) {
        return rows.figures().stream().filter(f -> f.name().equals(name)).findFirst().orElseThrow();
    }

    private static StatementHeadRow headOf(StatementRows rows, String kind) {
        return new StatementHeadRow(rows.statement().id(), rows.statement().documentId(), SHA, PARSER_ID, kind,
                "2026-08-23", "2026-10-28", "RECONCILED", rows.account());
    }

    private static List<TransactionRow> transactionRows() {
        return List.of(
                new TransactionRow("2026-10-20", "-50000.00", "COP", "UNCLASSIFIED", 2, 11, "TIENDA EJEMPLO",
                        null, null),
                new TransactionRow("2026-10-22", "20000.00", "COP", "CARD_PAYMENT", 2, 6, "Pago", null, null));
    }

    // ------------------------------------------------------------------ writing

    @Test
    void aCardStatementIsWrittenAsACardKindWithItsPrintedFiguresUnderCardNames() {
        StatementRows rows = mapper.toRows(importOf(card())).get(0);

        assertThat(rows.statement().kind()).isEqualTo(StatementKinds.CARD_STATEMENT);
        assertThat(rows.statement().parserId()).isEqualTo(PARSER_ID);
        assertThat(rows.account().kind()).isEqualTo("CREDIT_CARD");
        assertThat(rows.account().last4()).isEqualTo("1234");
        assertThat(names(rows)).containsExactlyInAnyOrder(
                FigureNames.OPENING_BALANCE, FigureNames.CLOSING_BALANCE,
                FigureNames.CARD_PREFIX + "NEW_CHARGES", FigureNames.CARD_PREFIX + "PAYMENTS",
                FigureNames.CARD_PREFIX + "TOTAL_DEBT");
        assertThat(figureNamed(rows, "CARD_PAYMENTS").amount()).isEqualTo("-20000.00");
        assertThat(figureNamed(rows, "CARD_PAYMENTS").line()).isEqualTo(19);
    }

    @Test
    void theOpeningBalanceIsWrittenAsARecomputedFigureNextToTheClosingBalance() {
        StatementRows rows = mapper.toRows(importOf(card())).get(0);

        // closing -40.000 minus the movements (-50.000 + 20.000) = -10.000 at the start.
        assertThat(figureNamed(rows, FigureNames.OPENING_BALANCE).amount()).isEqualTo("-10000.00");
        assertThat(figureNamed(rows, FigureNames.OPENING_BALANCE).line()).isEqualTo(24);
        assertThat(figureNamed(rows, FigureNames.CLOSING_BALANCE).amount()).isEqualTo("-40000.00");
    }

    @Test
    void movementsAreWrittenInDocumentOrderWithTheirTypeAndSource() {
        StatementRows rows = mapper.toRows(importOf(card())).get(0);

        assertThat(rows.movements()).extracting(MovementRow::type)
                .containsExactly("UNCLASSIFIED", "CARD_PAYMENT");
        assertThat(rows.sources()).extracting(MovementSourceRow::rowOrdinal).containsExactly(0, 1);
        assertThat(rows.sources()).extracting(MovementSourceRow::line).containsExactly(11, 6);
        assertThat(rows.sources()).extracting(MovementSourceRow::description)
                .containsExactly("TIENDA EJEMPLO", "Pago");
    }

    // ------------------------------------------------------------------ reading

    @Test
    void readingIgnoresAStoredOpeningBalanceAndRecomputesItFromTheClosingBalanceAndTheMovements() {
        StatementRows rows = mapper.toRows(importOf(card())).get(0);
        List<FigureRow> tampered = rows.figures().stream()
                .map(f -> f.name().equals(FigureNames.OPENING_BALANCE)
                        ? row(f.statementId(), f.name(), "999.00", f.page(), f.line()) : f)
                .toList();

        SourceDocument read = mapper.toDocument(headOf(rows, StatementKinds.CARD_STATEMENT), tampered,
                transactionRows());

        CardStatement statement = (CardStatement) read;
        assertThat(statement.openingBalance().money()).isEqualTo(cop("-10000.00"));
        assertThat(statement.closingBalance().money()).isEqualTo(cop("-40000.00"));
    }

    @Test
    void aCardStatementReadFromItsRowsIsTheSameStatementWithTheSameFiguresAndMovements() {
        StatementRows rows = mapper.toRows(importOf(card())).get(0);

        SourceDocument read = mapper.toDocument(headOf(rows, StatementKinds.CARD_STATEMENT), rows.figures(),
                transactionRows());

        assertThat(read).isEqualTo(card());
    }

    @Test
    void anUnknownCardFigureNameFailsLoudlyInsteadOfBeingDropped() {
        StatementRows rows = mapper.toRows(importOf(card())).get(0);
        List<FigureRow> figures = new ArrayList<>(rows.figures());
        figures.add(row(rows.statement().id(), "CARD_NOT_A_FIGURE", "1.00", 1, 1));

        assertThatThrownBy(() -> mapper.toDocument(headOf(rows, StatementKinds.CARD_STATEMENT), figures,
                transactionRows()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("CARD_NOT_A_FIGURE");
    }

    @Test
    void aFigureWithoutTheCardPrefixInACardStatementFailsLoudly() {
        StatementRows rows = mapper.toRows(importOf(card())).get(0);
        List<FigureRow> figures = new ArrayList<>(rows.figures());
        figures.add(row(rows.statement().id(), "TOTAL_CREDITS", "1.00", 1, 1));

        assertThatThrownBy(() -> mapper.toDocument(headOf(rows, StatementKinds.CARD_STATEMENT), figures,
                transactionRows()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("TOTAL_CREDITS");
    }

    @Test
    void anUnknownStatementKindFailsWithAClearException() {
        StatementRows rows = mapper.toRows(importOf(card())).get(0);

        assertThatThrownBy(() -> mapper.toDocument(headOf(rows, "FUND_STATEMENT"), rows.figures(),
                transactionRows()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("FUND_STATEMENT");
    }

    @Test
    void aCardStatementWithoutItsClosingBalanceFailsLoudly() {
        StatementRows rows = mapper.toRows(importOf(card())).get(0);
        List<FigureRow> withoutClosing = rows.figures().stream()
                .filter(f -> !f.name().equals(FigureNames.CLOSING_BALANCE)).toList();

        assertThatThrownBy(() -> mapper.toDocument(headOf(rows, StatementKinds.CARD_STATEMENT), withoutClosing,
                transactionRows()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(FigureNames.CLOSING_BALANCE);
    }
}
