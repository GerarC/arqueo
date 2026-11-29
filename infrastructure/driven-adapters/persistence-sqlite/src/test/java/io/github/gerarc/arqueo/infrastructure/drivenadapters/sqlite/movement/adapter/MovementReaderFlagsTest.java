package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The type and the internal-transfer flag of a line read from a live statement. Every value is invented. */
class MovementReaderFlagsTest {

    private static final String SHA = sha256Of("synthetic reader flags statement, January");
    private static final StatementPeriod JANUARY =
            new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

    private Path directory;
    private SqliteDatabase database;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        database = SyntheticData.openDatabase(directory);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void aPurchaseLineIsReadWithItsTypeAndIsNotAnInternalTransfer() {
        Account account = account();
        List<Transaction> transactions = List.of(transaction(SHA, LocalDate.of(2026, 1, 10), "-12000.00",
                "Compra Tienda Ejemplo", TransactionType.PURCHASE, null, 1, 1));
        AccountStatement statement = statement(SHA, account, JANUARY, transactions);
        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));

        List<StatementLine> lines = new MovementQueryAdapter(database).findLines(Optional.empty(),
                new DateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)));

        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).type()).isEqualTo(TransactionType.PURCHASE);
        assertThat(lines.get(0).internalTransfer()).isFalse();
    }
}
