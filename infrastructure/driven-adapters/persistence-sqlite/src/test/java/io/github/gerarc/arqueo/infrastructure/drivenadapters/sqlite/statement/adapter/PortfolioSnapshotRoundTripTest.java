package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioFigure;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioPosition;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Invented data: a made-up brokerage, cash digits, positions and amounts. A snapshot goes through the SQLite tables. */
class PortfolioSnapshotRoundTripTest {

    private static final String SNAPSHOT_SHA = sha256Of("synthetic portfolio snapshot for the round trip");
    private static final String ACCOUNT_SHA = sha256Of("synthetic account statement next to the snapshot");
    private static final Account BROKER =
            Account.identify(new Institution("example-broker"), AccountKind.BROKERAGE, "900077778888");
    private static final LocalDate AS_OF = LocalDate.of(2026, 3, 15);
    private static final StatementPeriod MARCH_TO_THE_15TH = new StatementPeriod(LocalDate.of(2026, 3, 1), AS_OF);
    private static final StatementPeriod MARCH = new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
    private static final List<String> FACT_TABLES = List.of(
            "document", "document_issue", "document_issue_param", "account", "statement", "statement_figure",
            "movement", "movement_source", "portfolio_position");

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

    private static PortfolioSnapshot snapshot() {
        Map<PortfolioFigure, SourcedMoney> figures = new EnumMap<>(PortfolioFigure.class);
        int line = 10;
        for (PortfolioFigure figure : PortfolioFigure.values()) {
            figures.put(figure, new SourcedMoney(cop("1000.00"), new SourceRef(SNAPSHOT_SHA, 1, line++)));
        }
        figures.put(PortfolioFigure.TOTAL_PORTFOLIO, new SourcedMoney(cop("123450.00"),
                new SourceRef(SNAPSHOT_SHA, 1, 40)));
        List<PortfolioPosition> positions = List.of(
                new PortfolioPosition(PositionKind.CASH_ACCOUNT, "CUENTA EJEMPLO", Optional.empty(),
                        Optional.empty(), Optional.empty(), cop("700.00"), new SourceRef(SNAPSHOT_SHA, 2, 3)),
                new PortfolioPosition(PositionKind.EQUITY, "EJEMPLO SA", Optional.of(new BigDecimal("10")),
                        Optional.of(cop("5000.00")), Optional.of(LocalDate.of(2025, 11, 3)), cop("50000.00"),
                        new SourceRef(SNAPSHOT_SHA, 2, 4)),
                new PortfolioPosition(PositionKind.FUND, "FONDO EJEMPLO", Optional.of(new BigDecimal("12.3456")),
                        Optional.of(cop("1000.00")), Optional.empty(), cop("12345.60"),
                        new SourceRef(SNAPSHOT_SHA, 2, 5)));
        return new PortfolioSnapshot(SNAPSHOT_SHA, BROKER, MARCH_TO_THE_15TH, AS_OF, figures, positions,
                ReconciliationStatus.RECONCILED);
    }

    private SqliteDatabase saveSnapshot(PortfolioSnapshot snapshot) {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        new DocumentCommandAdapter(database).saveImported(importOf(SNAPSHOT_SHA, List.of(snapshot), List.of()));
        return database;
    }

    private static String snapshotStatementId(SqliteDatabase database) {
        return Sql.text(database, "SELECT id FROM statement WHERE kind = 'PORTFOLIO_SNAPSHOT'");
    }

    @Test
    void savedSnapshotIsReadBackEqualWithItsFiguresAndItsPositionsInOrder() {
        PortfolioSnapshot snapshot = snapshot();
        SqliteDatabase database = saveSnapshot(snapshot);

        List<Statement> readBack = new StatementQueryAdapter(database).findBySha256(SNAPSHOT_SHA);

        assertThat(readBack).containsExactly(snapshot);
        PortfolioSnapshot stored = (PortfolioSnapshot) readBack.get(0);
        assertThat(stored.positions()).extracting(PortfolioPosition::label)
                .containsExactly("CUENTA EJEMPLO", "EJEMPLO SA", "FONDO EJEMPLO");
        assertThat(stored.positions().get(1).unitPrice()).contains(cop("5000.00"));
        assertThat(stored.positions().get(2).quantity()).contains(new BigDecimal("12.3456"));
        assertThat(stored.asOf()).isEqualTo(AS_OF);
    }

    @Test
    void thePositionsAreWrittenToTheirOwnTableInOrderWithTheirSources() {
        SqliteDatabase database = saveSnapshot(snapshot());

        assertThat(Sql.count(database, "SELECT COUNT(*) FROM portfolio_position")).isEqualTo(3);
        assertThat(Sql.column(database, "SELECT label FROM portfolio_position ORDER BY ordinal"))
                .containsExactly("CUENTA EJEMPLO", "EJEMPLO SA", "FONDO EJEMPLO");
        assertThat(Sql.text(database, "SELECT kind FROM portfolio_position WHERE label = 'EJEMPLO SA'"))
                .isEqualTo("EQUITY");
        assertThat(Sql.text(database, "SELECT line FROM portfolio_position WHERE label = 'EJEMPLO SA'"))
                .isEqualTo("4");
    }

    @Test
    void aSnapshotStoresNoOpeningBalanceAndItsTotalUnderTheClosingAndPortfolioNames() {
        SqliteDatabase database = saveSnapshot(snapshot());
        String statementId = snapshotStatementId(database);

        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM statement_figure WHERE statement_id = '" + statementId
                        + "' AND name = 'OPENING_BALANCE'")).isZero();
        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM statement_figure WHERE statement_id = '" + statementId
                        + "' AND name = 'CLOSING_BALANCE'")).isEqualTo(1);
        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM statement_figure WHERE statement_id = '" + statementId
                        + "' AND name = 'PORTFOLIO_TOTAL_PORTFOLIO'")).isEqualTo(1);
    }

    @Test
    void theOverviewOfASnapshotHasAnEmptyOpeningBalanceAndTheTotalAsItsClosingBalance() {
        SqliteDatabase database = saveSnapshot(snapshot());

        List<StatementOverview> overviews = new StatementQueryAdapter(database).findOverviews();

        assertThat(overviews).singleElement().satisfies(overview -> {
            assertThat(overview.openingBalance()).isEmpty();
            assertThat(overview.closingBalance().money()).isEqualTo(cop("123450.00"));
            assertThat(overview.period()).isEqualTo(MARCH_TO_THE_15TH);
            assertThat(overview.account()).isEqualTo(BROKER);
        });
    }

    @Test
    void aStrayPositionRowOnAnAccountStatementDoesNotChangeWhatItReadsBack() {
        AccountStatement account = SyntheticData.statement(ACCOUNT_SHA, SyntheticData.account(), MARCH, List.of());
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        new DocumentCommandAdapter(database).saveImported(importOf(ACCOUNT_SHA, account));
        String accountStatementId = Sql.text(database, "SELECT id FROM statement WHERE kind = 'ACCOUNT_STATEMENT'");
        Sql.execute(database,
                "INSERT INTO portfolio_position (id, statement_id, ordinal, kind, label, amount, currency, page, line,"
                        + " created_at, updated_at, version) VALUES (?, ?, 0, 'CASH_ACCOUNT', 'STRAY', '1.00', 'COP',"
                        + " 1, 1, ?, ?, 1)",
                FactIds.figure(UUID.fromString(accountStatementId), "STRAY").toString(), accountStatementId,
                SyntheticData.AT.toString(), SyntheticData.AT.toString());

        assertThat(new StatementQueryAdapter(database).findBySha256(ACCOUNT_SHA)).containsExactly(account);
    }

    @Test
    void aStoredPortfolioFigureWithAnUnknownNameIsRefusedWhenReadBack() {
        SqliteDatabase database = saveSnapshot(snapshot());
        insertFigure(database, "PORTFOLIO_BOGUS");

        assertThatThrownBy(() -> new StatementQueryAdapter(database).findBySha256(SNAPSHOT_SHA))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unknown portfolio statement figure in the database: PORTFOLIO_BOGUS");
    }

    @Test
    void aStoredFigureWithoutThePortfolioPrefixIsRefusedWhenReadBack() {
        SqliteDatabase database = saveSnapshot(snapshot());
        insertFigure(database, "FUND_ADDITIONS");

        assertThatThrownBy(() -> new StatementQueryAdapter(database).findBySha256(SNAPSHOT_SHA))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unknown portfolio statement figure in the database: FUND_ADDITIONS");
    }

    @Test
    void aPositionThatCannotBeWrittenRollsBackTheWholeSnapshot() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        // Test-only fault injection, as in TransactionRollbackTest: the trigger exists only in this test database.
        Sql.execute(database, "CREATE TRIGGER synthetic_abort_on_position BEFORE INSERT ON portfolio_position"
                + " BEGIN SELECT RAISE(ABORT, 'synthetic failure'); END");
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        DocumentImport imported = importOf(SNAPSHOT_SHA, List.of(snapshot()), List.of());

        assertThatThrownBy(() -> commands.saveImported(imported))
                .isInstanceOf(SqliteAdapterException.class);

        for (String table : FACT_TABLES) {
            assertThat(Sql.count(database, "SELECT COUNT(*) FROM " + table)).as(table).isZero();
        }
        Sql.execute(database, "DROP TRIGGER synthetic_abort_on_position");
        commands.saveImported(imported);
        assertThat(new StatementQueryAdapter(database).findBySha256(SNAPSHOT_SHA)).containsExactly(snapshot());
    }

    private static void insertFigure(SqliteDatabase database, String name) {
        UUID statementId = UUID.fromString(snapshotStatementId(database));
        Sql.execute(database,
                "INSERT INTO statement_figure (id, statement_id, name, amount, currency, page, line, created_at,"
                        + " updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)",
                FactIds.figure(statementId, name).toString(), statementId.toString(), name, "1.00", "COP", 1, 30,
                SyntheticData.AT.toString(), SyntheticData.AT.toString());
    }
}
