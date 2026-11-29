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
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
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

/** Invented data: a made-up fund, account digits, units and amounts. A fund statement goes through the SQLite tables. */
class FundStatementRoundTripTest {

    private static final String FUND_SHA = sha256Of("synthetic fund statement for the round trip");
    private static final Account FUND =
            Account.identify(new Institution("example-fund"), AccountKind.INVESTMENT_FUND, "900055556666");
    private static final StatementPeriod MARCH =
            new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));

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

    private static SourcedDecimal decimal(String value, int line) {
        return new SourcedDecimal(new BigDecimal(value), new SourceRef(FUND_SHA, 1, line));
    }

    private static FundStatement fund() {
        Map<FundFigure, SourcedMoney> figures = new EnumMap<>(FundFigure.class);
        figures.put(FundFigure.ADDITIONS, new SourcedMoney(cop("50000.00"), new SourceRef(FUND_SHA, 1, 10)));
        figures.put(FundFigure.WITHDRAWALS, new SourcedMoney(cop("-20000.00"), new SourceRef(FUND_SHA, 1, 11)));
        figures.put(FundFigure.NET_YIELD, new SourcedMoney(cop("1250.00"), new SourceRef(FUND_SHA, 1, 12)));
        figures.put(FundFigure.WITHHOLDING, new SourcedMoney(cop("-40.00"), new SourceRef(FUND_SHA, 1, 13)));
        List<Transaction> movements = List.of(
                new Transaction(LocalDate.of(2026, 3, 5), cop("50000.00"), "Aporte Ejemplo",
                        TransactionType.FUND_DEPOSIT, Optional.empty(), Optional.empty(),
                        new SourceRef(FUND_SHA, 2, 4)),
                new Transaction(LocalDate.of(2026, 3, 20), cop("-20000.00"), "Retiro Ejemplo",
                        TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(),
                        new SourceRef(FUND_SHA, 2, 9)));
        return new FundStatement(FUND_SHA, FUND, MARCH,
                new SourcedMoney(cop("100000.00"), new SourceRef(FUND_SHA, 1, 4)),
                new SourcedMoney(cop("131250.00"), new SourceRef(FUND_SHA, 1, 20)),
                decimal("1000.5000", 6), decimal("1050.5000", 7), decimal("124.9762", 8), figures,
                decimal("1.2500", 21), decimal("0.1000", 22), movements, ReconciliationStatus.RECONCILED);
    }

    private SqliteDatabase saveFund(FundStatement fund) {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        new DocumentCommandAdapter(database).saveImported(importOf(FUND_SHA, List.of(fund), List.of()));
        return database;
    }

    private static String statementId(SqliteDatabase database) {
        return Sql.text(database, "SELECT id FROM statement WHERE kind = 'FUND_STATEMENT'");
    }

    @Test
    void savedFundStatementIsReadBackEqualWithItsFiguresUnitsPercentagesAndSources() {
        FundStatement fund = fund();
        SqliteDatabase database = saveFund(fund);

        List<Statement> readBack = new StatementQueryAdapter(database).findBySha256(FUND_SHA);

        assertThat(readBack).containsExactly(fund);
        FundStatement stored = (FundStatement) readBack.get(0);
        assertThat(stored.closingUnits().value()).isEqualByComparingTo("1050.5000");
        assertThat(stored.unitValue().value()).isEqualByComparingTo("124.9762");
        assertThat(stored.unitValue().source()).isEqualTo(new SourceRef(FUND_SHA, 1, 8));
        assertThat(stored.figures().get(FundFigure.WITHHOLDING).money()).isEqualTo(cop("-40.00"));
    }

    @Test
    void theStatementIsStoredWithTheFundKindAndItsOverviewReportsTheClosingBalance() {
        SqliteDatabase database = saveFund(fund());

        assertThat(Sql.text(database, "SELECT kind FROM statement")).isEqualTo("FUND_STATEMENT");
        List<StatementOverview> overviews = new StatementQueryAdapter(database).findOverviews();
        assertThat(overviews).singleElement().satisfies(overview -> {
            assertThat(overview.account()).isEqualTo(FUND);
            assertThat(overview.openingBalance().orElseThrow().money()).isEqualTo(cop("100000.00"));
            assertThat(overview.closingBalance().money()).isEqualTo(cop("131250.00"));
        });
    }

    @Test
    void unitsAndPercentagesAreStoredWithTheNoCurrencyCodeAndMoneyFiguresWithTheirCurrency() {
        SqliteDatabase database = saveFund(fund());

        assertThat(Sql.text(database, "SELECT currency FROM statement_figure WHERE name = 'FUND_UNIT_VALUE'"))
                .isEqualTo("XXX");
        assertThat(Sql.text(database, "SELECT currency FROM statement_figure WHERE name = 'FUND_NET_RETURN_PERCENT'"))
                .isEqualTo("XXX");
        assertThat(Sql.text(database, "SELECT currency FROM statement_figure WHERE name = 'FUND_ADDITIONS'"))
                .isEqualTo("COP");
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM statement_figure WHERE name = 'FUND_ADDITIONS'"))
                .isEqualTo(1);
    }

    @Test
    void aStoredFundFigureWithAnUnknownNameIsRefusedWhenReadBack() {
        SqliteDatabase database = saveFund(fund());
        insertFigure(database, "FUND_BOGUS");

        assertThatThrownBy(() -> new StatementQueryAdapter(database).findBySha256(FUND_SHA))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unknown fund statement figure in the database: FUND_BOGUS");
    }

    @Test
    void aStoredFigureWithoutTheFundPrefixIsRefusedWhenReadBack() {
        SqliteDatabase database = saveFund(fund());
        insertFigure(database, "BOGUS");

        assertThatThrownBy(() -> new StatementQueryAdapter(database).findBySha256(FUND_SHA))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unknown fund statement figure in the database: BOGUS");
    }

    private static void insertFigure(SqliteDatabase database, String name) {
        UUID statementId = UUID.fromString(statementId(database));
        Sql.execute(database,
                "INSERT INTO statement_figure (id, statement_id, name, amount, currency, page, line, created_at,"
                        + " updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)",
                FactIds.figure(statementId, name).toString(), statementId.toString(), name, "1.00", "COP", 1, 30,
                SyntheticData.AT.toString(), SyntheticData.AT.toString());
    }
}
