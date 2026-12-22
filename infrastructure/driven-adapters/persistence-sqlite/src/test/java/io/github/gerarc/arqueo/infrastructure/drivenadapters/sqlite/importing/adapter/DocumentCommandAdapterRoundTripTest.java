package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import io.github.gerarc.arqueo.domain.statement.model.Term;
import io.github.gerarc.arqueo.domain.statement.model.LineDetail;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.ArrayList;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import java.util.UUID;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.*;
import static org.assertj.core.api.Assertions.assertThat;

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
        List<Statement> readBack = new StatementQueryAdapter(database).findBySha256(SHA);

        assertThat(readBack).containsExactly(statement);
        AccountStatement stored = (AccountStatement) readBack.get(0);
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
                .findBySha256(SHA).get(0);

        assertThat(stored.transactions()).extracting(Transaction::description)
                .containsExactly("Compra Tienda Ejemplo", "Abono  Nomina Ejemplo", "Cuota Préstamo Ejemplo",
                        "Compra Tienda Ejemplo");
    }

    @Test
    void factsRoundTripWithTheirKindAndDetail() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement plain = statement(SHA, account(), MARCH, transactions());
        AccountStatement statement = new AccountStatement(plain.fileSha256(), plain.account(), plain.period(),
                plain.openingBalance(), plain.closingBalance(), plain.transactions(), plain.summary(),
                plain.reconciliation(), List.of(
                        new Fact(FactKind.INTEREST_EARNED, "",
                                new SourcedMoney(cop("1500.00"), new SourceRef(SHA, 3, 3))),
                        new Fact(FactKind.TAX, "withholding",
                                new SourcedMoney(cop("-300.00"), new SourceRef(SHA, 3, 4)))));

        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));
        AccountStatement stored = (AccountStatement) new StatementQueryAdapter(database)
                .findBySha256(SHA).get(0);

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
        assertThat(overview.openingBalance().orElseThrow().money()).isEqualTo(cop("500000.00"));
        assertThat(overview.closingBalance().money()).isEqualTo(cop("464000.50"));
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

    @Test
    void readingAgainReplacesTheFiguresKeepsTheMovementsAndMarksTheDocument() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter documents = new DocumentCommandAdapter(database);
        AccountStatement first = statement(SHA, account(), MARCH, transactions());
        documents.saveImported(importOf(SHA, first));
        DocumentImport original = importOf(SHA, first);
        List<List<UUID>> movements = documents.findMovementIds(original.documentId());
        AccountStatement richer = new AccountStatement(first.fileSha256(), first.account(), first.period(),
                first.openingBalance(), first.closingBalance(), first.transactions(), first.summary(),
                first.reconciliation(), List.of(new Fact(FactKind.INTEREST_EARNED, "",
                        new SourcedMoney(cop("1500.00"), new SourceRef(SHA, 3, 3)))));
        DocumentImport again = importOf(SHA, richer);

        documents.replaceReading(new DocumentImport(again.documentId(), again.sha256(), again.parserId(),
                again.statements(), List.of(), again.at(), 2));

        StatementQueryAdapter query = new StatementQueryAdapter(database);
        assertThat(query.findBySha256(SHA).get(0)).isEqualTo(richer);
        assertThat(documents.findMovementIds(original.documentId())).isEqualTo(movements);
        assertThat(documents.findBySha256(SHA).orElseThrow().parserRevision()).isEqualTo(2);
        assertThat(query.findOverviews()).singleElement()
                .satisfies(overview -> assertThat(overview.readAgain()).isTrue());
    }

    @Test
    void lineDetailsAndTermsReadBackAsTheyWereStored() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement plain = statement(SHA, account(), MARCH, transactions());
        List<Transaction> detailed = new ArrayList<>(plain.transactions());
        Transaction first = detailed.get(0);
        detailed.set(0, new Transaction(first.date(), first.amount(), first.description(), first.type(),
                first.category(), first.balanceAfter(), first.source(), Optional.of(new LineDetail(Optional.of(1),
                Optional.of(12), Optional.of(cop("900.00")), Optional.of(new BigDecimal("1.5")), Optional.empty()))));
        AccountStatement stored = new AccountStatement(plain.fileSha256(), plain.account(), plain.period(),
                plain.openingBalance(), plain.closingBalance(), detailed, plain.summary(), plain.reconciliation(),
                plain.facts(), List.of(new Term(TermKind.DUE_DATE, "", "2024-04-15", new SourceRef(SHA, 1, 4))));

        new DocumentCommandAdapter(database).saveImported(importOf(SHA, stored));

        assertThat(new StatementQueryAdapter(database).findBySha256(SHA)).containsExactly(stored);
    }

}
