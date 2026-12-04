package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter;

import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.mapper.StatementMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.repository.StatementReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.StatementKinds;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/** SQLite implementation of {@link StatementQueryPort}. One connection per call. */
public final class StatementQueryAdapter implements StatementQueryPort {

    private final SqliteDatabase database;
    private final StatementMapper mapper = new StatementMapper();

    public StatementQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<StatementOverview> findOverviews() {
        try (Connection connection = database.connect()) {
            StatementReader reader = new StatementReader(connection);
            return reader.findHeads().stream()
                    .map(head -> mapper.toOverview(head, reader.findFigures(head.statementId())))
                    .toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public List<Statement> findBySha256(String sha256) {
        try (Connection connection = database.connect()) {
            StatementReader reader = new StatementReader(connection);
            return reader.findHeadsBySha256(sha256).stream()
                    .map(head -> mapper.toDocument(
                            head, reader.findFigures(head.statementId()), reader.findTransactions(head.statementId()),
                            // Only a portfolio snapshot has positions; the other kinds skip the extra query.
                            StatementKinds.PORTFOLIO_SNAPSHOT.equals(head.kind())
                                    ? reader.findPositions(head.statementId()) : List.of()))
                    .toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
