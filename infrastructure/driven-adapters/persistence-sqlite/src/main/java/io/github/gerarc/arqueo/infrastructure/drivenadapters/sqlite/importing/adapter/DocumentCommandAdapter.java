package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import io.github.gerarc.arqueo.domain.importing.model.*;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.mapper.DocumentMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.repository.DocumentRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.mapper.StatementMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.repository.StatementReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.repository.StatementWriter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementHeadRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementRows;

import java.util.*;

/**
 * SQLite implementation of {@link DocumentCommandPort}. One handle per call; saving a document (all its statements) is one
 * transaction, so a failure leaves nothing behind.
 */
public final class DocumentCommandAdapter implements DocumentCommandPort {

    private final System.Logger log = System.getLogger(DocumentCommandAdapter.class.getName());
    private final SqliteDatabase database;
    private final DocumentMapper documentMapper = new DocumentMapper();
    private final StatementMapper statementMapper = new StatementMapper();

    public DocumentCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public Optional<KnownDocument> findBySha256(String sha256) {
        return database.jdbi().withHandle(handle -> new DocumentRepository(handle)
                    .findLiveBySha256(sha256)
                    .map(documentMapper::toKnown));
    }

    @Override
    public List<OverlappingStatement> findOverlapping(UUID accountId, Currency currency, StatementPeriod period) {
        return database.jdbi().withHandle(handle -> {
            StatementReader reader = new StatementReader(handle);
            List<StatementHeadRow> heads = reader.findOverlappingHeads(
                    accountId.toString(), currency.getCurrencyCode(), period.from().toString(), period.to().toString());
            return heads.stream()
                    .map(head -> statementMapper.toOverlapping(head, reader.findKeys(head.statementId())))
                    .toList();
        });
    }

    @Override
    public ImportCounts saveImported(DocumentImport imported) {
        List<StatementRows> rows = statementMapper.toRows(imported);
        return database.jdbi().withHandle(handle -> {
            ImportCounts saved = handle.inTransaction(inner -> {
                DocumentRepository documents = new DocumentRepository(handle);
                documents.upsert(
                        imported.documentId(), imported.sha256(), DocumentStatus.IMPORTED, imported.parserId(),
                        imported.at());
                documents.replaceIssues(
                        imported.documentId(),
                        documentMapper.toIssueRows(imported.documentId(), imported.issues()),
                        imported.at());
                documents.setRevision(imported.documentId(), imported.parserRevision());
                StatementWriter writer = new StatementWriter(handle);
                int created = 0;
                int matched = 0;
                for (StatementRows statementRows : rows) {
                    ImportCounts counts = writer.write(statementRows, imported.at());
                    created += counts.newMovements();
                    matched += counts.matchedMovements();
                }
                return new ImportCounts(created, matched);
            });
            log.log(System.Logger.Level.DEBUG, "Saved imported document {0}: {1} new, {2} matched movements",
                    imported.sha256().substring(0, 8), saved.newMovements(), saved.matchedMovements());
            return saved;
        });
    }

    @Override
    public List<List<UUID>> findMovementIds(UUID documentId) {
        return database.jdbi().withHandle(handle ->
                new StatementReader(handle).findMovementIds(documentId.toString()));
    }

    @Override
    public void replaceReading(DocumentImport reading) {
        List<StatementRows> rows = statementMapper.toRows(reading);
        database.jdbi().useHandle(handle -> handle.inTransaction(inner -> {
            StatementWriter writer = new StatementWriter(handle);
            rows.forEach(statement -> writer.replaceFigures(statement, reading.at()));
            new DocumentRepository(handle)
                    .markReadAgain(reading.documentId(), reading.parserRevision(), reading.at());
            return null;
        }));
    }

    @Override
    public void saveRejected(DocumentRejection rejection) {
        if (rejection.status() == DocumentStatus.IMPORTED) {
            throw new SqliteAdapterException("A rejection is never IMPORTED");
        }
        UUID documentId = FactIds.document(rejection.sha256());
        database.jdbi().useHandle(handle -> {
            handle.inTransaction(inner -> {
                DocumentRepository documents = new DocumentRepository(handle);
                if (documents.findLiveBySha256(rejection.sha256())
                        .filter(row -> DocumentStatus.IMPORTED.name().equals(row.status())).isPresent()) {
                    return null; // a document that is already imported is never downgraded to a rejection
                }
                documents.upsert(documentId, rejection.sha256(), rejection.status(), null, rejection.at());
                log.log(System.Logger.Level.DEBUG, "Saved rejected document {0}: {1}",
                        rejection.sha256().substring(0, 8), rejection.status());
                documents.replaceIssues(
                        documentId,
                        documentMapper.toRejectionRows(documentId, rejection.code(), rejection.params()),
                        rejection.at());
                return null;
            });
        });
    }
}
