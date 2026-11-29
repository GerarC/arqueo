package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.audit.model.AuditDocument;
import io.github.gerarc.arqueo.domain.audit.model.FlaggedMovement;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuditQueryAdapterTest {

    private static final String SHA_IMPORTED = sha256Of("synthetic audit statement");
    private static final String SHA_REJECTED = sha256Of("synthetic audit rejected document");
    private static final StatementPeriod JANUARY =
            new StatementPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    private static final Instant AT = Instant.parse("2026-03-20T12:00:00Z");

    private Path directory;
    private AuditQueryAdapter queries;

    @BeforeEach
    void seedDatabase() {
        directory = newWorkingDirectory();
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        commands.saveImported(importOf(SHA_IMPORTED, statement(SHA_IMPORTED, account(), JANUARY, List.of(
                transaction(SHA_IMPORTED, LocalDate.of(2025, 1, 12), "-20.00", "Synthetic unclassified inside",
                        TransactionType.UNCLASSIFIED, null, 1, 1),
                transaction(SHA_IMPORTED, LocalDate.of(2025, 1, 25), "-30.00", "Synthetic unclassified outside",
                        TransactionType.UNCLASSIFIED, null, 1, 2),
                transaction(SHA_IMPORTED, LocalDate.of(2025, 1, 14), "-40.00", "Synthetic purchase",
                        TransactionType.PURCHASE, null, 1, 3)))));
        commands.saveRejected(new DocumentRejection(
                SHA_REJECTED, DocumentStatus.FAILED, "ROW_PARSE_FAILED", Map.of(), AT));
        queries = new AuditQueryAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void findDocumentsListsTheImportedAndTheRejectedDocument() {
        List<AuditDocument> documents = queries.findDocuments();

        assertThat(documents).extracting(AuditDocument::sha256)
                .containsExactlyInAnyOrder(SHA_IMPORTED, SHA_REJECTED);
        assertThat(documents).extracting(AuditDocument::status)
                .containsExactlyInAnyOrder(DocumentStatus.IMPORTED, DocumentStatus.FAILED);
    }

    @Test
    void findUnclassifiedReturnsOnlyUnclassifiedMovementsInsideTheRange() {
        List<FlaggedMovement> flagged =
                queries.findUnclassified(new DateRange(LocalDate.of(2025, 1, 10), LocalDate.of(2025, 1, 20)));

        assertThat(flagged).hasSize(1);
        assertThat(flagged.getFirst().description()).isEqualTo("Synthetic unclassified inside");
        assertThat(flagged.getFirst().type()).isEqualTo(TransactionType.UNCLASSIFIED);
        assertThat(flagged.getFirst().date()).isEqualTo(LocalDate.of(2025, 1, 12));
    }
}
