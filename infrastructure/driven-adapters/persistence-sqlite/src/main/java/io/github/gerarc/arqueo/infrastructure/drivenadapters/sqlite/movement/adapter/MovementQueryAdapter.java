package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.adapter;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.mapper.MovementMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.repository.MovementReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.row.StatementLineRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** SQLite implementation of {@link MovementQueryPort}. One connection per call. */
public final class MovementQueryAdapter implements MovementQueryPort {

    private final SqliteDatabase database;
    private final MovementMapper mapper = new MovementMapper();

    public MovementQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<StatementLine> findLines(Optional<UUID> accountId, DateRange overlapping) {
        String from = overlapping.from().toString();
        String to = overlapping.to().toString();
        try (Connection connection = database.connect()) {
            MovementReader reader = new MovementReader(connection);
            List<StatementLineRow> rows = accountId.isPresent()
                    ? reader.findLines(accountId.get().toString(), from, to)
                    : reader.findLines(from, to);
            return rows.stream().map(mapper::toLine).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
