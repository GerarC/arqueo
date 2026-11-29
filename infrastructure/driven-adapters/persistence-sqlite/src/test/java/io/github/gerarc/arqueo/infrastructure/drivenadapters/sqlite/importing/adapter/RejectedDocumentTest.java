package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.AT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RejectedDocumentTest {

    private static final String SHA = sha256Of("synthetic document that cannot be read");
    private static final Instant LATER = Instant.parse("2026-03-21T09:30:00Z");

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
    void failedDocumentIsKnownWithItsCodeAndParametersVisibleAsOverview() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);

        commands.saveRejected(new DocumentRejection(SHA, DocumentStatus.FAILED, "ROW_PARSE_FAILED",
                Map.of("page", "2", "line", "14"), AT));

        KnownDocument known = commands.findBySha256(SHA).orElseThrow();
        assertThat(known.status()).isEqualTo(DocumentStatus.FAILED);
        assertThat(known.attempts()).isEqualTo(1);
        assertThat(known.parserId()).isEmpty();
        assertThat(known.documentId()).isEqualTo(FactIds.document(SHA));
        assertThat(new DocumentQueryAdapter(database).findRejected()).containsExactly(
                new DocumentOverview(FactIds.document(SHA), SHA, DocumentStatus.FAILED, "ROW_PARSE_FAILED",
                        Map.of("page", "2", "line", "14")));
    }

    @Test
    void repeatedAttemptUpdatesStatusCountsAttemptsAndKeepsOneLiveIssue() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        commands.saveRejected(new DocumentRejection(SHA, DocumentStatus.FAILED, "ROW_PARSE_FAILED",
                Map.of("page", "2"), AT));

        commands.saveRejected(new DocumentRejection(SHA, DocumentStatus.UNSUPPORTED, "NO_PARSER", Map.of(), LATER));

        KnownDocument known = commands.findBySha256(SHA).orElseThrow();
        assertThat(known.status()).isEqualTo(DocumentStatus.UNSUPPORTED);
        assertThat(known.attempts()).isEqualTo(2);
        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM document_issue WHERE document_id = ? AND deleted_at IS NULL",
                FactIds.document(SHA).toString())).isEqualTo(1);
        assertThat(new DocumentQueryAdapter(database).findRejected()).containsExactly(
                new DocumentOverview(FactIds.document(SHA), SHA, DocumentStatus.UNSUPPORTED, "NO_PARSER", Map.of()));
    }

    @Test
    void rejectionOfALiveImportedDocumentLeavesTheImportIntact() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        StatementPeriod march = new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
        AccountStatement statement = statement(SHA, account(), march, List.of(
                transaction(SHA, LocalDate.of(2026, 3, 2), "-138000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 14)));
        commands.saveImported(importOf(SHA, statement));
        KnownDocument before = commands.findBySha256(SHA).orElseThrow();
        long versionBefore = Long.parseLong(Sql.text(database, "SELECT version FROM document WHERE sha256 = ?", SHA));

        commands.saveRejected(new DocumentRejection(SHA, DocumentStatus.FAILED, "ROW_PARSE_FAILED",
                Map.of("page", "2"), LATER));

        assertThat(commands.findBySha256(SHA)).contains(before);
        assertThat(Long.parseLong(Sql.text(database, "SELECT version FROM document WHERE sha256 = ?", SHA)))
                .isEqualTo(versionBefore);
        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM document_issue WHERE severity = 'ERROR' AND deleted_at IS NULL")).isZero();
        assertThat(new DocumentQueryAdapter(database).findRejected()).isEmpty();
        assertThat(new StatementQueryAdapter(database).findBySha256(SHA)).contains(statement);
        assertThat(new StatementQueryAdapter(database).findOverviews()).hasSize(1);
    }

    @Test
    void laterSuccessfulImportTurnsTheDocumentImportedAndTombstonesItsIssues() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        commands.saveRejected(new DocumentRejection(SHA, DocumentStatus.FAILED, "ROW_PARSE_FAILED",
                Map.of("page", "2"), AT));
        commands.saveRejected(new DocumentRejection(SHA, DocumentStatus.UNSUPPORTED, "NO_PARSER", Map.of(), LATER));
        long versionBefore = Long.parseLong(Sql.text(database,
                "SELECT version FROM document WHERE sha256 = ?", SHA));

        StatementPeriod march = new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
        commands.saveImported(importOf(SHA, statement(SHA, account(), march, List.of(
                transaction(SHA, LocalDate.of(2026, 3, 2), "-138000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 14)))));

        KnownDocument known = commands.findBySha256(SHA).orElseThrow();
        assertThat(known.status()).isEqualTo(DocumentStatus.IMPORTED);
        assertThat(known.documentId()).isEqualTo(FactIds.document(SHA));
        assertThat(known.attempts()).isEqualTo(3);
        long versionAfter = Long.parseLong(Sql.text(database, "SELECT version FROM document WHERE sha256 = ?", SHA));
        assertThat(versionAfter).isGreaterThan(versionBefore);
        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM document_issue WHERE code = 'NO_PARSER' AND deleted_at IS NOT NULL"))
                .isEqualTo(1);
        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM document_issue WHERE deleted_at IS NULL")).isZero();
        assertThat(new DocumentQueryAdapter(database).findRejected()).isEmpty();
        assertThat(new StatementQueryAdapter(database).findBySha256(SHA)).isNotEmpty();
    }

}
