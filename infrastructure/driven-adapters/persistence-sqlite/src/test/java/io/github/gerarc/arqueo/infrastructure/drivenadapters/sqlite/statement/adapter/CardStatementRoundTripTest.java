package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Invented data: a made-up bank, card digits and amounts. A card statement goes through the real SQLite tables. */
class CardStatementRoundTripTest {

    private static final String CARD_SHA = sha256Of("synthetic card statement for the round trip");
    private static final String ACCOUNT_SHA = sha256Of("synthetic account statement next to the card");
    private static final Instant AT = Instant.parse("2026-11-01T12:00:00Z");
    private static final String PARSER_ID = "nu-card";
    private static final Account CARD =
            Account.identifyByLast4(new Institution("nu"), AccountKind.CREDIT_CARD, "1234");
    private static final StatementPeriod OCTOBER =
            new StatementPeriod(LocalDate.of(2026, 9, 23), LocalDate.of(2026, 10, 28));

    private Path directory;

    @BeforeEach
    void newDirectory() {
        directory = newWorkingDirectory();
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    private static List<Transaction> movements() {
        return List.of(
                new Transaction(LocalDate.of(2026, 10, 20), cop("-73800.00"), "TIENDA EJEMPLO",
                        TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(),
                        new SourceRef(CARD_SHA, 2, 11)),
                new Transaction(LocalDate.of(2026, 10, 22), cop("73800.00"), "Pago",
                        TransactionType.CARD_PAYMENT, Optional.empty(), Optional.empty(),
                        new SourceRef(CARD_SHA, 2, 6)),
                new Transaction(LocalDate.of(2026, 10, 27), cop("-9500.00"), "Cobro por cuota de manejo",
                        TransactionType.COMMISSION, Optional.empty(), Optional.empty(),
                        new SourceRef(CARD_SHA, 2, 4)));
    }

    private static CardStatement card() {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        figures.put(CardFigure.NEW_CHARGES, new SourcedMoney(cop("73800.00"), new SourceRef(CARD_SHA, 1, 9)));
        figures.put(CardFigure.MANAGEMENT_FEE, new SourcedMoney(cop("9500.00"), new SourceRef(CARD_SHA, 1, 17)));
        figures.put(CardFigure.PAYMENTS, new SourcedMoney(cop("-73800.00"), new SourceRef(CARD_SHA, 1, 19)));
        figures.put(CardFigure.CREDIT_LIMIT, new SourcedMoney(cop("2500000.00"), new SourceRef(CARD_SHA, 1, 10)));
        figures.put(CardFigure.TOTAL_DEBT, new SourcedMoney(cop("9500.00"), new SourceRef(CARD_SHA, 1, 24)));
        // Closing = minus the total debt; the opening is derived: -9.500 - (-9.500) = 0.
        return new CardStatement(CARD_SHA, CARD, OCTOBER, new SourcedMoney(cop("-9500.00"),
                new SourceRef(CARD_SHA, 1, 24)), movements(), figures, ReconciliationStatus.RECONCILED);
    }

    private static DocumentImport cardImport(CardStatement statement) {
        return new DocumentImport(FactIds.document(CARD_SHA), CARD_SHA, PARSER_ID,
                List.of(new ImportedStatement(0, statement, MovementKeys.of(statement.transactions()))), List.of(), AT);
    }

    @Test
    void savedCardStatementIsReadBackEqualWithItsFiguresSourcesAndMovementOrder() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        CardStatement card = card();

        new DocumentCommandAdapter(database).saveImported(cardImport(card));
        List<Statement> readBack = new StatementQueryAdapter(database).findBySha256(CARD_SHA);

        assertThat(readBack).containsExactly(card);
        CardStatement stored = (CardStatement) readBack.get(0);
        assertThat(stored.transactions()).extracting(Transaction::type)
                .containsExactly(TransactionType.UNCLASSIFIED, TransactionType.CARD_PAYMENT,
                        TransactionType.COMMISSION);
        assertThat(stored.figures().get(CardFigure.PAYMENTS).money()).isEqualTo(cop("-73800.00"));
        assertThat(stored.figures().get(CardFigure.PAYMENTS).source()).isEqualTo(new SourceRef(CARD_SHA, 1, 19));
    }

    @Test
    void theOverviewOfAStoredCardReportsItsDerivedOpeningAndItsClosingBalance() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);

        new DocumentCommandAdapter(database).saveImported(cardImport(card()));
        List<StatementOverview> overviews = new StatementQueryAdapter(database).findOverviews();

        assertThat(overviews).hasSize(1);
        StatementOverview overview = overviews.get(0);
        assertThat(overview.account()).isEqualTo(CARD);
        assertThat(overview.period()).isEqualTo(OCTOBER);
        assertThat(overview.openingBalance().orElseThrow().money()).isEqualTo(cop("0.00"));
        assertThat(overview.closingBalance().money()).isEqualTo(cop("-9500.00"));
        assertThat(overview.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
    }

    @Test
    void aCardAndAnAccountStatementStoredSideBySideReadBackAsTheirOwnKinds() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement savings = statement(ACCOUNT_SHA, account(), OCTOBER, List.of(
                new Transaction(LocalDate.of(2026, 10, 3), cop("50000.00"), "Recibiste de Persona Ejemplo",
                        TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(),
                        new SourceRef(ACCOUNT_SHA, 2, 3))));
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);

        commands.saveImported(cardImport(card()));
        commands.saveImported(importOf(ACCOUNT_SHA, savings));
        StatementQueryAdapter queries = new StatementQueryAdapter(database);

        assertThat(queries.findBySha256(CARD_SHA)).containsExactly(card());
        assertThat(queries.findBySha256(ACCOUNT_SHA)).containsExactly(savings);
        assertThat(queries.findOverviews()).hasSize(2);
    }
}
