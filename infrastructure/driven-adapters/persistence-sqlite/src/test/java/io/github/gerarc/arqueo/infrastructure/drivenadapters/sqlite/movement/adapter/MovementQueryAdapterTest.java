package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.cop;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.otherAccount;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Reads of the movement lines of live statements. Every number, date and description is invented.
 */
class MovementQueryAdapterTest {

    private static final String SHA_JAN = sha256Of("synthetic movement statement, January");
    private static final String SHA_JAN_OVERLAP = sha256Of("synthetic movement statement, January overlap");
    private static final String SHA_YEAR_END = sha256Of("synthetic movement statement, year end");
    private static final String SHA_MARCH = sha256Of("synthetic movement statement, March");
    private static final String SHA_OTHER = sha256Of("synthetic movement statement, other account");
    private static final StatementPeriod JANUARY =
            new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
    private static final StatementPeriod JANUARY_OVERLAP =
            new StatementPeriod(LocalDate.of(2026, 1, 15), LocalDate.of(2026, 2, 14));
    private static final StatementPeriod YEAR_END =
            new StatementPeriod(LocalDate.of(2024, 12, 15), LocalDate.of(2025, 1, 14));
    private static final StatementPeriod MARCH =
            new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
    private static final String PURCHASE = "Compra Tienda Ejemplo";
    private static final String TRANSFER = "Abono Ejemplo";
    private static final String DELETED_AT = "2026-04-01T00:00:00Z";

    private Path directory;
    private SqliteDatabase database;
    private MovementQueryAdapter adapter;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        database = SyntheticData.openDatabase(directory);
        adapter = new MovementQueryAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void linesOfOneAccountNeverAppearWhenAnotherAccountIsAsked() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1)));
        save(SHA_OTHER, otherAccount(), JANUARY, List.of(
                transaction(SHA_OTHER, LocalDate.of(2026, 1, 11), "-34000.00", "Pago Servicio Ejemplo",
                        TransactionType.THIRD_PARTY_TRANSFER, null, 1, 1)));

        List<StatementLine> mine = adapter.findLines(Optional.of(FactIds.account(account())), january());
        List<StatementLine> theirs = adapter.findLines(Optional.of(FactIds.account(otherAccount())), january());

        assertThat(mine).extracting(StatementLine::description).containsExactly(PURCHASE);
        assertThat(mine).allMatch(line -> line.accountId().equals(FactIds.account(account())));
        assertThat(theirs).extracting(StatementLine::description).containsExactly("Pago Servicio Ejemplo");
        assertThat(theirs).allMatch(line -> line.accountId().equals(FactIds.account(otherAccount())));
    }

    @Test
    void emptyAccountIdReturnsLinesOfEveryAccount() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1)));
        save(SHA_OTHER, otherAccount(), JANUARY, List.of(
                transaction(SHA_OTHER, LocalDate.of(2026, 1, 11), "-34000.00", "Pago Servicio Ejemplo",
                        TransactionType.THIRD_PARTY_TRANSFER, null, 1, 1)));

        List<StatementLine> all = adapter.findLines(Optional.empty(), january());

        assertThat(all).hasSize(2);
        assertThat(all).extracting(StatementLine::accountId)
                .containsExactlyInAnyOrder(FactIds.account(account()), FactIds.account(otherAccount()));
    }

    @Test
    void statementCrossingTheYearEndIsReturnedForRangesInBothYears() {
        save(SHA_YEAR_END, account(), YEAR_END, List.of(
                transaction(SHA_YEAR_END, LocalDate.of(2024, 12, 20), "-40000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1),
                transaction(SHA_YEAR_END, LocalDate.of(2025, 1, 5), "-25000.00", TRANSFER,
                        TransactionType.INTERNAL_TRANSFER, null, 1, 2)));

        List<StatementLine> inDecember = adapter.findLines(Optional.empty(),
                new DateRange(LocalDate.of(2024, 12, 1), LocalDate.of(2024, 12, 31)));
        List<StatementLine> inJanuary = adapter.findLines(Optional.empty(),
                new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)));

        assertThat(inDecember).hasSize(2);
        assertThat(inJanuary).hasSize(2);
        assertThat(inJanuary).allMatch(line -> line.periodFrom().equals(LocalDate.of(2024, 12, 15)));
    }

    @Test
    void statementsNotOverlappingTheRangeAreExcluded() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1)));
        save(SHA_MARCH, account(), MARCH, List.of(
                transaction(SHA_MARCH, LocalDate.of(2026, 3, 3), "-9000.00", "Cargo Ejemplo",
                        TransactionType.MANAGEMENT_FEE, null, 1, 1)));

        List<StatementLine> february = adapter.findLines(Optional.empty(),
                new DateRange(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)));
        List<StatementLine> januaryOnly = adapter.findLines(Optional.empty(), january());

        assertThat(february).isEmpty();
        assertThat(januaryOnly).extracting(StatementLine::sha256).containsExactly(SHA_JAN);
    }

    @Test
    void movementInTwoOverlappingStatementsGivesOneLinePerStatementWithItsOwnSourceRef() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 25), "138000.00", TRANSFER,
                        TransactionType.INTERNAL_TRANSFER, null, 1, 13)));
        save(SHA_JAN_OVERLAP, account(), JANUARY_OVERLAP, List.of(
                transaction(SHA_JAN_OVERLAP, LocalDate.of(2026, 1, 25), "138000.00", TRANSFER,
                        TransactionType.INTERNAL_TRANSFER, null, 2, 4)));

        List<StatementLine> lines = adapter.findLines(Optional.empty(), january());

        assertThat(lines).hasSize(2);
        assertThat(lines.get(0).movementId()).isEqualTo(lines.get(1).movementId());
        assertThat(lines).extracting(StatementLine::sha256).containsExactly(SHA_JAN, SHA_JAN_OVERLAP);
        assertThat(lines.get(0).source()).isEqualTo(new SourceRef(SHA_JAN, 1, 13));
        assertThat(lines.get(1).source()).isEqualTo(new SourceRef(SHA_JAN_OVERLAP, 2, 4));
        assertThat(lines).extracting(StatementLine::statementId)
                .containsExactly(FactIds.statement(FactIds.document(SHA_JAN), 0),
                        FactIds.statement(FactIds.document(SHA_JAN_OVERLAP), 0));
    }

    @Test
    void softDeletedStatementIsExcluded() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1)));
        assertThat(adapter.findLines(Optional.empty(), january())).hasSize(1);

        Sql.execute(database, "UPDATE statement SET deleted_at = ? WHERE id = ?",
                DELETED_AT, FactIds.statement(FactIds.document(SHA_JAN), 0).toString());

        assertThat(adapter.findLines(Optional.empty(), january())).isEmpty();
    }

    @Test
    void softDeletedDocumentIsExcluded() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1)));
        assertThat(adapter.findLines(Optional.empty(), january())).hasSize(1);

        Sql.execute(database, "UPDATE document SET deleted_at = ? WHERE sha256 = ?", DELETED_AT, SHA_JAN);

        assertThat(adapter.findLines(Optional.empty(), january())).isEmpty();
    }

    @Test
    void softDeletedMovementIsExcludedAndTheOtherMovementsStay() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1),
                transaction(SHA_JAN, LocalDate.of(2026, 1, 25), "138000.00", TRANSFER,
                        TransactionType.INTERNAL_TRANSFER, null, 1, 2)));
        UUID removed = adapter.findLines(Optional.empty(), january()).stream()
                .filter(line -> line.description().equals(PURCHASE))
                .findFirst().orElseThrow().movementId();

        Sql.execute(database, "UPDATE movement SET deleted_at = ? WHERE id = ?", DELETED_AT, removed.toString());

        assertThat(adapter.findLines(Optional.empty(), january()))
                .extracting(StatementLine::description).containsExactly(TRANSFER);
    }

    @Test
    void softDeletedMovementSourceExcludesOnlyThatLine() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1),
                transaction(SHA_JAN, LocalDate.of(2026, 1, 25), "138000.00", TRANSFER,
                        TransactionType.INTERNAL_TRANSFER, null, 1, 2)));

        Sql.execute(database,
                "UPDATE movement_source SET deleted_at = ? WHERE statement_id = ? AND row_ordinal = ?",
                DELETED_AT, FactIds.statement(FactIds.document(SHA_JAN), 0).toString(), 0);

        assertThat(adapter.findLines(Optional.empty(), january()))
                .extracting(StatementLine::description).containsExactly(TRANSFER);
    }

    @Test
    void documentsThatFailedOrWereUnsupportedAreExcluded() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1)));
        assertThat(adapter.findLines(Optional.empty(), january())).hasSize(1);

        Sql.execute(database, "UPDATE document SET status = ? WHERE sha256 = ?", "FAILED", SHA_JAN);
        assertThat(adapter.findLines(Optional.empty(), january())).isEmpty();

        Sql.execute(database, "UPDATE document SET status = ? WHERE sha256 = ?", "UNSUPPORTED", SHA_JAN);
        assertThat(adapter.findLines(Optional.empty(), january())).isEmpty();
    }

    @Test
    void linesAreOrderedByPeriodStartThenDocumentHashThenRowOrder() {
        save(SHA_MARCH, account(), MARCH, List.of(
                transaction(SHA_MARCH, LocalDate.of(2026, 3, 3), "-9000.00", "Cargo Ejemplo",
                        TransactionType.MANAGEMENT_FEE, null, 1, 1)));
        // Same period start: the order between the two documents is their hash order.
        String first = sha256Of("synthetic ordering document A");
        String second = sha256Of("synthetic ordering document B");
        String lowerHash = first.compareTo(second) < 0 ? first : second;
        String higherHash = lowerHash.equals(first) ? second : first;
        save(higherHash, otherAccount(), JANUARY, List.of(
                transaction(higherHash, LocalDate.of(2026, 1, 9), "-1000.00", "Cuota Ejemplo Alta",
                        TransactionType.PURCHASE, null, 1, 1)));
        save(lowerHash, account(), JANUARY, List.of(
                transaction(lowerHash, LocalDate.of(2026, 1, 20), "-2000.00", "Compra Ejemplo Baja",
                        TransactionType.PURCHASE, null, 1, 1),
                transaction(lowerHash, LocalDate.of(2026, 1, 5), "-3000.00", "Compra Ejemplo Segunda",
                        TransactionType.PURCHASE, null, 1, 2),
                transaction(lowerHash, LocalDate.of(2026, 1, 12), "-4000.00", "Compra Ejemplo Tercera",
                        TransactionType.PURCHASE, null, 1, 3)));

        List<StatementLine> lines = adapter.findLines(Optional.empty(), new DateRange(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31)));

        assertThat(lines).extracting(StatementLine::description).containsExactly(
                "Compra Ejemplo Baja", "Compra Ejemplo Segunda", "Compra Ejemplo Tercera",
                "Cuota Ejemplo Alta", "Cargo Ejemplo");
        assertThat(lines).extracting(StatementLine::rowOrdinal).containsExactly(0, 1, 2, 0, 0);
    }

    @Test
    void balanceAfterIsPresentWithItsCurrencyWhenThePrintedStatementHasOne() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, "488000.00", 1, 1)));

        StatementLine line = adapter.findLines(Optional.empty(), january()).get(0);

        assertThat(line.balanceAfter()).contains(Money.of("488000.00", "COP"));
        assertThat(line.balanceAfter().orElseThrow().currency().getCurrencyCode()).isEqualTo("COP");
    }

    @Test
    void balanceAfterIsAbsentWhenThePrintedStatementHasNoBalanceColumn() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1)));

        StatementLine line = adapter.findLines(Optional.empty(), january()).get(0);

        assertThat(line.balanceAfter()).isEmpty();
    }

    @Test
    void amountsKeepTheirExactScaleAndSign() {
        save(SHA_JAN, account(), JANUARY, List.of(
                transaction(SHA_JAN, LocalDate.of(2026, 1, 10), "-12000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1),
                transaction(SHA_JAN, LocalDate.of(2026, 1, 25), "138000.50", TRANSFER,
                        TransactionType.INTERNAL_TRANSFER, null, 1, 2)));

        List<StatementLine> lines = adapter.findLines(Optional.empty(), january());

        assertThat(lines.get(0).amount()).isEqualTo(cop("-12000.00"));
        assertThat(lines.get(0).amount().amount().scale()).isEqualTo(2);
        assertThat(lines.get(0).amount().amount().toPlainString()).isEqualTo("-12000.00");
        assertThat(lines.get(1).amount().amount().toPlainString()).isEqualTo("138000.50");
        assertThat(lines.get(1).amount().currency().getCurrencyCode()).isEqualTo("COP");
    }

    private void save(String sha, Account account, StatementPeriod period, List<Transaction> transactions) {
        AccountStatement statement = statement(sha, account, period, transactions);
        new DocumentCommandAdapter(database).saveImported(importOf(sha, statement));
    }

    private static DateRange january() {
        return new DateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
    }
}
