package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.spi.StatementImporter;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.transfer.model.TransferDetectionResult;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

class ImportFileUseCaseTest {

    private static final Account ACCOUNT =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
    private static final byte[] CONTENT = "rows".getBytes(StandardCharsets.UTF_8);

    private final FakeDocumentCommandPort store = new FakeDocumentCommandPort();
    private final List<Object> events = new java.util.ArrayList<>();

    private ImportFileUseCase useCase(Function<String, List<Statement>> reader) {
        StatementImporter importer = new StatementImporter() {
            @Override
            public String id() {
                return "csv";
            }

            @Override
            public String label() {
                return "CSV";
            }

            @Override
            public String extension() {
                return "csv";
            }

            @Override
            public List<Statement> read(byte[] content, String sha256) {
                return reader.apply(sha256);
            }
        };
        return new ImportFileUseCase(() -> List.of(importer), store, new FakeClock(Instant.parse("2026-06-01T10:00:00Z")),
                () -> new TransferDetectionResult(0, 0), () -> new ApplyResult(0, 0, 0), events::add);
    }

    private static Statement statement(String sha, ReconciliationStatus status) {
        SourceRef ref = new SourceRef(sha, 1, 1);
        SourcedMoney opening = new SourcedMoney(Money.of("100", "COP"), ref);
        SourcedMoney closing = new SourcedMoney(Money.of("130", "COP"), ref);
        Transaction credit = new Transaction(LocalDate.of(2026, 1, 5), Money.of("30", "COP"), "Deposit",
                TransactionType.PURCHASE, Optional.empty(), Optional.empty(), ref);
        return new AccountStatement(sha, ACCOUNT, new StatementPeriod(LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 31)), opening, closing, List.of(credit),
                new AccountStatementSummary(closing, opening, Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty()), status);
    }

    @Test
    void aReconciledFileIsStoredAndReportedAsImported() {
        store.withCountsToReturn(new ImportCounts(1, 0));

        FileImportResult result = useCase(sha -> List.of(statement(sha, ReconciliationStatus.RECONCILED)))
                .importFile("csv", CONTENT);

        assertThat(result).isInstanceOfSatisfying(Imported.class, imported -> {
            assertThat(imported.parserId()).isEqualTo("csv");
            assertThat(imported.newMovements()).isEqualTo(1);
        });
        assertThat(store.savedImports()).hasSize(1);
        assertThat(events).singleElement().isInstanceOfSatisfying(
                io.github.gerarc.arqueo.domain.importing.model.StatementImportedEvent.class,
                event -> assertThat(event.newMovements()).isEqualTo(1));
    }

    @Test
    void aStatementThatDoesNotReconcileIsNeverStored() {
        FileImportResult result = useCase(sha -> List.of(statement(sha, ReconciliationStatus.NOT_RECONCILED)))
                .importFile("csv", CONTENT);

        assertThat(result).isInstanceOfSatisfying(Failed.class,
                failed -> assertThat(failed.code()).isEqualTo("import.notReconciled"));
        assertThat(store.savedImports()).isEmpty();
        assertThat(store.savedRejections()).hasSize(1);
        assertThat(events).singleElement().isInstanceOfSatisfying(
                io.github.gerarc.arqueo.domain.importing.model.StatementRejectedEvent.class,
                event -> assertThat(event.code()).isEqualTo("import.notReconciled"));
    }

    @Test
    void anImporterThatThrowsFailsTheFileWithoutLeakingItsMessage() {
        FileImportResult result = useCase(sha -> {
            throw new IllegalStateException("text of the file");
        }).importFile("csv", CONTENT);

        assertThat(result).isInstanceOfSatisfying(Failed.class, failed -> {
            assertThat(failed.code()).isEqualTo("import.unexpectedError");
            assertThat(failed.params()).isEmpty();
        });
        assertThat(store.savedImports()).isEmpty();
    }

    @Test
    void anUnknownImporterFailsWithoutReadingAnything() {
        FileImportResult result = useCase(sha -> List.of()).importFile("missing", CONTENT);

        assertThat(result).isInstanceOfSatisfying(Failed.class,
                failed -> assertThat(failed.code()).isEqualTo("import.importer.unknown"));
        assertThat(store.savedImports()).isEmpty();
    }
}
