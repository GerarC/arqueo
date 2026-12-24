package io.github.gerarc.arqueo.application.importing.service.impl;

import io.github.gerarc.arqueo.application.importing.service.StatementStorage;
import io.github.gerarc.arqueo.application.importing.utils.OverlapCheck;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class DefaultStatementStorage implements StatementStorage {

    private final DocumentCommandPort documents;
    private final ClockPort clock;

    public DefaultStatementStorage(DocumentCommandPort documents, ClockPort clock) {
        this.documents = documents;
        this.clock = clock;
    }

    /** The overlap is checked per ledger, that is per account and currency; all is stored in one transaction. */
    @Override
    public Imported save(String sha256, String parserId, int parserRevision, List<Statement> statements) {
        List<ImportedStatement> imported = new ArrayList<>(statements.size());
        List<DocumentIssue> issues = new ArrayList<>();
        for (int ordinal = 0; ordinal < statements.size(); ordinal++) {
            Statement statement = statements.get(ordinal);
            List<MovementKey> keys = MovementKeys.of(statement.transactions());
            List<OverlappingStatement> overlapping = documents.findOverlapping(
                    statement.account().id(), statement.currency(), statement.period());
            issues.addAll(OverlapCheck.check(statement.period(), keys, overlapping));
            imported.add(new ImportedStatement(ordinal, statement, keys));
        }
        ImportCounts counts = documents.saveImported(new DocumentImport(FactIds.document(sha256), sha256, parserId,
                imported, issues, clock.now(), parserRevision));
        Statement first = statements.getFirst();
        return new Imported(sha256, parserId, first.account(), first.period(),
                counts.newMovements(), counts.matchedMovements(), issues);
    }

    /** What the user classified must stay where it is, so the movements must be the same ones. */
    @Override
    public boolean replaceIfSameMovements(KnownDocument known, StatementParser parser, List<Statement> statements) {
        List<ImportedStatement> reading = new ArrayList<>();
        List<List<UUID>> movements = new ArrayList<>();
        for (int ordinal = 0; ordinal < statements.size(); ordinal++) {
            Statement statement = statements.get(ordinal);
            List<MovementKey> keys = MovementKeys.of(statement.transactions());
            UUID accountId = statement.account().id();
            movements.add(keys.stream().map(key -> FactIds.movement(accountId, key.value())).toList());
            reading.add(new ImportedStatement(ordinal, statement, keys));
        }
        if (!movements.equals(documents.findMovementIds(known.documentId()))) {
            return false;
        }
        documents.replaceReading(new DocumentImport(known.documentId(), known.sha256(), parser.id(), reading,
                List.of(), clock.now(), parser.revision()));
        return true;
    }
}
