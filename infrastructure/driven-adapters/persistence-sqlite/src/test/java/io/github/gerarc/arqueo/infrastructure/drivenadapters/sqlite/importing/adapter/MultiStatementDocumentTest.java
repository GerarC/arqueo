package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * A document with one statement per currency section (ADR 0024 and the 6b decisions): the statements are stored in
 * one transaction, read back in ordinal order, overlap per currency, and fail together. Invented data only.
 */
class MultiStatementDocumentTest {

    private static final String SHA = sha256Of("synthetic document with a peso and a dollar section");
    private static final String PESOS_ONLY_SHA = sha256Of("synthetic document with a peso section only");
    private static final Currency COP = Currency.getInstance("COP");
    private static final Currency USD = Currency.getInstance("USD");
    private static final StatementPeriod MARCH =
            new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
    private static final List<String> FACT_TABLES = List.of(
            "document", "document_issue", "document_issue_param", "account", "statement", "statement_figure",
            "movement", "movement_source");

    private Path directory;

    @BeforeEach
    void newDirectory() {
        directory = newWorkingDirectory();
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    private static List<Transaction> pesoRows() {
        return List.of(
                transaction(SHA, LocalDate.of(2026, 3, 2), "-120000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 10),
                transaction(SHA, LocalDate.of(2026, 3, 9), "35000.00", "Abono Ejemplo",
                        TransactionType.CARD_PAYMENT, null, 1, 11));
    }

    private static Transaction dollarRow(LocalDate date, String amount, String description, int line) {
        return new Transaction(date, Money.of(amount, USD.getCurrencyCode()), description,
                TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(), new SourceRef(SHA, 2, line));
    }

    private static List<Transaction> dollarRows() {
        return List.of(dollarRow(LocalDate.of(2026, 3, 4), "-40.00", "Compra Exterior Ejemplo", 5));
    }

    /** A statement of the same account in dollars: invented opening, movements and closing balances. */
    private static AccountStatement dollarStatement(List<Transaction> rows) {
        BigDecimal closing = new BigDecimal("1000.00");
        for (Transaction row : rows) {
            closing = closing.add(row.amount().amount());
        }
        SourcedMoney zero = new SourcedMoney(Money.of("0.00", USD.getCurrencyCode()), new SourceRef(SHA, 2, 1));
        return new AccountStatement(SHA, account(), MARCH,
                new SourcedMoney(Money.of("1000.00", USD.getCurrencyCode()), new SourceRef(SHA, 2, 4)),
                new SourcedMoney(Money.of(closing.toPlainString(), USD.getCurrencyCode()), new SourceRef(SHA, 2, 40)),
                rows,
                new AccountStatementSummary(zero, zero, Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty()),
                ReconciliationStatus.RECONCILED);
    }

    private static AccountStatement pesoStatement(String sha, List<Transaction> rows) {
        return statement(sha, account(), MARCH, rows);
    }

    @Test
    void theStatementsOfADocumentAreStoredTogetherAndReadBackInOrdinalOrder() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement pesos = pesoStatement(SHA, pesoRows());
        AccountStatement dollars = dollarStatement(dollarRows());
        // The dollar section comes first in the document: the read must follow the ordinal, not the currency code.
        DocumentImport imported = importOf(SHA, List.of(dollars, pesos), List.of());

        ImportCounts counts = new DocumentCommandAdapter(database).saveImported(imported);
        List<Statement> readBack = new StatementQueryAdapter(database).findBySha256(SHA);

        assertThat(counts).isEqualTo(new ImportCounts(3, 0));
        assertThat(readBack).containsExactly(dollars, pesos);
        assertThat(readBack.get(0).currency()).isEqualTo(USD);
        assertThat(readBack.get(1).currency()).isEqualTo(COP);
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM statement")).isEqualTo(2);
        assertThat(new StatementQueryAdapter(database).findOverviews()).hasSize(2);
    }

    @Test
    void anOverlapOfAPesoStatementIsNotAnOverlapOfADollarPeriodOfTheSameAccount() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        AccountStatement pesos = pesoStatement(PESOS_ONLY_SHA, pesoRows());
        commands.saveImported(importOf(PESOS_ONLY_SHA, pesos));

        assertThat(commands.findOverlapping(FactIds.account(account()), COP, MARCH)).hasSize(1);
        assertThat(commands.findOverlapping(FactIds.account(account()), USD, MARCH)).isEmpty();
    }

    @Test
    void eachCurrencyOfTheSameDocumentOverlapsOnlyItsOwnLedger() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        AccountStatement pesos = pesoStatement(SHA, pesoRows());
        AccountStatement dollars = dollarStatement(dollarRows());
        commands.saveImported(importOf(SHA, List.of(pesos, dollars), List.of()));

        assertThat(commands.findOverlapping(FactIds.account(account()), COP, MARCH)).singleElement()
                .satisfies(overlap -> assertThat(overlap.keys()).isEqualTo(MovementKeys.of(pesoRows())));
        assertThat(commands.findOverlapping(FactIds.account(account()), USD, MARCH)).singleElement()
                .satisfies(overlap -> assertThat(overlap.keys()).isEqualTo(MovementKeys.of(dollarRows())));
    }

    @Test
    void aSecondStatementThatFailsRollsBackTheWholeDocumentIncludingTheFirst() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement pesos = pesoStatement(SHA, pesoRows());
        AccountStatement dollars = dollarStatement(dollarRows());
        // The dollar movement carries a currency code that is not three letters: the movement table rejects it.
        List<MovementKey> brokenKeys = new ArrayList<>(MovementKeys.of(dollars.transactions()));
        MovementKey broken = brokenKeys.get(0);
        brokenKeys.set(0, new MovementKey(broken.date(), broken.amount(), "USDX", broken.descriptionKey(),
                broken.occurrence()));
        DocumentImport imported = new DocumentImport(FactIds.document(SHA), SHA, SyntheticData.PARSER_ID,
                List.of(new ImportedStatement(0, pesos, MovementKeys.of(pesos.transactions())),
                        new ImportedStatement(1, dollars, brokenKeys)),
                List.of(), SyntheticData.AT);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);

        assertThatThrownBy(() -> commands.saveImported(imported))
                .isInstanceOf(SqliteAdapterException.class)
                .hasCauseInstanceOf(SQLException.class);

        for (String table : FACT_TABLES) {
            assertThat(Sql.count(database, "SELECT COUNT(*) FROM " + table)).as(table).isZero();
        }
        assertThat(commands.findBySha256(SHA)).isEmpty();
        assertThat(new StatementQueryAdapter(database).findBySha256(SHA)).isEmpty();

        // The same document imports cleanly once the data is right: nothing half-written blocks it.
        assertThat(commands.saveImported(importOf(SHA, List.of(pesos, dollars), List.of())))
                .isEqualTo(new ImportCounts(3, 0));
        assertThat(new StatementQueryAdapter(database).findBySha256(SHA)).containsExactly(pesos, dollars);
    }
}
