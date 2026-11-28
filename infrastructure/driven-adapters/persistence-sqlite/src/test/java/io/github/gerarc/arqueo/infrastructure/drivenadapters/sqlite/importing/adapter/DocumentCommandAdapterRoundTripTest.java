package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.PARSER_ID;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.cop;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.SourceDocument;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentCommandAdapterRoundTripTest {

    private static final String SHA = sha256Of("synthetic statement one");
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

    @Test
    void savedStatementIsReadBackEqualWithExactAmountsSourcesAndOrder() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement statement = statement(SHA, account(), MARCH, transactions());

        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));
        Optional<SourceDocument> readBack = new StatementQueryAdapter(database).findBySha256(SHA);

        assertThat(readBack).isEqualTo(Optional.of(statement));
        AccountStatement stored = (AccountStatement) readBack.orElseThrow();
        assertThat(stored.transactions()).hasSize(4);
        assertThat(stored.transactions().get(0).amount().amount().toPlainString()).isEqualTo("-138000.00");
        assertThat(stored.transactions().get(1).amount().amount().toPlainString()).isEqualTo("250000.50");
        // Row order is the document order, not the date order.
        assertThat(stored.transactions().get(2).date()).isEqualTo(LocalDate.of(2026, 3, 4));
        assertThat(stored.transactions().get(2).balanceAfter()).isEmpty();
        assertThat(stored.transactions().get(2).source()).isEqualTo(new SourceRef(SHA, 2, 3));
    }

    @Test
    void descriptionsAreKeptAsPrintedIncludingSpacesAndAccents() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement statement = statement(SHA, account(), MARCH, transactions());

        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));
        AccountStatement stored = (AccountStatement) new StatementQueryAdapter(database)
                .findBySha256(SHA).orElseThrow();

        assertThat(stored.transactions()).extracting(Transaction::description)
                .containsExactly("Compra Tienda Ejemplo", "Abono  Nomina Ejemplo", "Cuota Préstamo Ejemplo",
                        "Compra Tienda Ejemplo");
    }

    @Test
    void summaryWithEveryOptionalComponentRoundTrips() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatementSummary full = new AccountStatementSummary(
                new SourcedMoney(cop("250000.50"), new SourceRef(SHA, 3, 1)),
                new SourcedMoney(cop("286000.00"), new SourceRef(SHA, 3, 2)),
                Optional.of(new SourcedMoney(cop("1500.00"), new SourceRef(SHA, 3, 3))),
                Optional.of(new SourcedMoney(cop("300.00"), new SourceRef(SHA, 3, 4))),
                Optional.of(new SourcedMoney(cop("4000.00"), new SourceRef(SHA, 3, 5))),
                Optional.of(new SourcedMoney(cop("5000.00"), new SourceRef(SHA, 3, 6))));
        AccountStatement statement = statement(SHA, account(), MARCH, transactions(), full);

        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));
        AccountStatement stored = (AccountStatement) new StatementQueryAdapter(database)
                .findBySha256(SHA).orElseThrow();

        assertThat(stored.summary()).isEqualTo(full);
        assertThat(stored).isEqualTo(statement);
    }

    @Test
    void summaryWithoutOptionalComponentsReadsBackAsAbsent() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement statement = statement(SHA, account(), MARCH, transactions());

        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));
        AccountStatement stored = (AccountStatement) new StatementQueryAdapter(database)
                .findBySha256(SHA).orElseThrow();

        assertThat(stored.summary().interestPaid()).isEmpty();
        assertThat(stored.summary().withholdingTax()).isEmpty();
        assertThat(stored.summary().financialTransactionTax()).isEmpty();
        assertThat(stored.summary().withdrawalCosts()).isEmpty();
        assertThat(stored).isEqualTo(statement);
    }

    @Test
    void overviewReportsPeriodBalancesAndReconciliation() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement statement = statement(SHA, account(), MARCH, transactions());

        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));
        List<StatementOverview> overviews = new StatementQueryAdapter(database).findOverviews();

        assertThat(overviews).hasSize(1);
        StatementOverview overview = overviews.get(0);
        assertThat(overview.sha256()).isEqualTo(SHA);
        assertThat(overview.documentId()).isEqualTo(FactIds.document(SHA));
        assertThat(overview.parserId()).isEqualTo(PARSER_ID);
        assertThat(overview.account()).isEqualTo(account());
        assertThat(overview.period()).isEqualTo(MARCH);
        assertThat(overview.openingBalance()).isEqualTo(cop("500000.00"));
        assertThat(overview.closingBalance()).isEqualTo(cop("464000.50"));
        assertThat(overview.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
    }

    @Test
    void unknownHashReadsAsEmptyAndEmptyDatabaseHasNoOverviews() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);

        assertThat(new StatementQueryAdapter(database).findBySha256(sha256Of("never imported"))).isEmpty();
        assertThat(new StatementQueryAdapter(database).findOverviews()).isEmpty();
    }

    private static List<Transaction> transactions() {
        return List.of(
                transaction(SHA, LocalDate.of(2026, 3, 2), "-138000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, "362000.00", 1, 14),
                transaction(SHA, LocalDate.of(2026, 3, 5), "250000.50", "Abono  Nomina Ejemplo",
                        TransactionType.PAYROLL_INCOME, "612000.50", 1, 15),
                transaction(SHA, LocalDate.of(2026, 3, 4), "-10000.00", "Cuota Préstamo Ejemplo",
                        TransactionType.CARD_PAYMENT, null, 2, 3),
                // Same day, description and amount as the first row: a legitimate repeat.
                transaction(SHA, LocalDate.of(2026, 3, 2), "-138000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, "464000.50", 2, 4));
    }
}
