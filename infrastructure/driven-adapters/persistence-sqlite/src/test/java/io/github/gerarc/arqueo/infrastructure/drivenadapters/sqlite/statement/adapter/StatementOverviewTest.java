package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.OPENING_BALANCE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.cop;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The overview of a stored statement carries the opening and closing balances with the page and line of
 * their figure rows. Every number is invented.
 */
class StatementOverviewTest {

    private static final String SHA = sha256Of("synthetic overview statement, April");
    private static final StatementPeriod APRIL =
            new StatementPeriod(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30));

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
    void openingAndClosingBalancesAreSourcedMoneyWithThePageAndLineOfTheirFigureRows() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement statement = statement(SHA, account(), APRIL, List.of(
                transaction(SHA, LocalDate.of(2026, 4, 3), "-20000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 5),
                transaction(SHA, LocalDate.of(2026, 4, 9), "150000.00", "Abono Ejemplo",
                        TransactionType.INTERNAL_TRANSFER, null, 2, 1)));
        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));

        List<StatementOverview> overviews = new StatementQueryAdapter(database).findOverviews();

        assertThat(overviews).hasSize(1);
        StatementOverview overview = overviews.get(0);
        assertThat(overview.statementId()).isEqualTo(FactIds.statement(FactIds.document(SHA), 0));
        assertThat(overview.accountId()).isEqualTo(FactIds.account(account()));
        assertThat(overview.period()).isEqualTo(APRIL);
        // The opening balance is printed on page 1, line 4, and the closing balance on page 2, line 40
        // (see SyntheticData.statement).
        assertThat(overview.openingBalance().orElseThrow())
                .isEqualTo(new SourcedMoney(cop(OPENING_BALANCE), new SourceRef(SHA, 1, 4)));
        assertThat(overview.closingBalance())
                .isEqualTo(new SourcedMoney(cop("630000.00"), new SourceRef(SHA, 2, 40)));
    }

    @Test
    void theClosingBalanceIsTheOpeningBalancePlusTheStoredTransactions() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement statement = statement(SHA, account(), APRIL, List.of(
                transaction(SHA, LocalDate.of(2026, 4, 3), "-20000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 5),
                transaction(SHA, LocalDate.of(2026, 4, 9), "150000.00", "Abono Ejemplo",
                        TransactionType.INTERNAL_TRANSFER, null, 2, 1)));
        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));

        StatementOverview overview = new StatementQueryAdapter(database).findOverviews().get(0);

        assertThat(overview.closingBalance().money().amount().compareTo(
                overview.openingBalance().orElseThrow().money().amount().add(new java.math.BigDecimal("130000.00"))))
                .isZero();
        assertThat(overview.openingBalance().orElseThrow().money().amount().scale()).isEqualTo(2);
    }
}
