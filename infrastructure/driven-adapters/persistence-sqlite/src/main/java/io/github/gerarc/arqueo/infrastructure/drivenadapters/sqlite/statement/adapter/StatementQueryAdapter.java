package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter;

import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.mapper.StatementMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.repository.StatementReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.StatementKinds;

import java.util.List;
import java.util.Objects;

/** SQLite implementation of {@link StatementQueryPort}. One handle per call. */
public final class StatementQueryAdapter implements StatementQueryPort {

    private final SqliteDatabase database;
    private final StatementMapper mapper = new StatementMapper();

    public StatementQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<StatementOverview> findOverviews() {
        return database.jdbi().withHandle(handle -> {
            StatementReader reader = new StatementReader(handle);
            return reader.findHeads().stream()
                    .map(head -> mapper.toOverview(head, reader.findFigures(head.statementId())))
                    .toList();
        });
    }

    @Override
    public List<Statement> findBySha256(String sha256) {
        return database.jdbi().withHandle(handle -> {
            StatementReader reader = new StatementReader(handle);
            return reader.findHeadsBySha256(sha256).stream()
                    .map(head -> mapper.toDocument(
                            head, reader.findFigures(head.statementId()), reader.findTransactions(head.statementId()),
                            // Only a portfolio snapshot has positions; the other kinds skip the extra query.
                            StatementKinds.PORTFOLIO_SNAPSHOT.equals(head.kind())
                                    ? reader.findPositions(head.statementId()) : List.of())
                            .withTerms(mapper.toTerms(head.sha256(), reader.findTerms(head.statementId()))))
                    .toList();
        });
    }
}
