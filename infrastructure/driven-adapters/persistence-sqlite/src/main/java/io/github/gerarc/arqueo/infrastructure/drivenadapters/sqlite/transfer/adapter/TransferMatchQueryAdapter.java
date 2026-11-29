package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferPair;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.mapper.TransferMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.repository.TransferMatchRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.ActiveMatchRow;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;

/** SQLite implementation of {@link TransferMatchQueryPort}. One connection per call. */
public final class TransferMatchQueryAdapter implements TransferMatchQueryPort {

    private final SqliteDatabase database;
    private final TransferMapper mapper = new TransferMapper();

    public TransferMatchQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<TransferCandidate> findUnmatchedCandidates() {
        try (Connection connection = database.connect()) {
            return new TransferMatchRepository(connection).findUnmatchedCandidates().stream()
                    .map(mapper::toCandidate).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public Set<TransferPair> findExistingPairs() {
        try (Connection connection = database.connect()) {
            Set<TransferPair> pairs = new HashSet<>();
            new TransferMatchRepository(connection).findAllPairs()
                    .forEach(ids -> pairs.add(mapper.toPair(ids[0], ids[1])));
            return pairs;
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public List<InternalTransferView> findActive(OptionalInt year) {
        try (Connection connection = database.connect()) {
            TransferMatchRepository repository = new TransferMatchRepository(connection);
            List<ActiveMatchRow> rows = year.isPresent()
                    ? repository.findActive(LocalDate.of(year.getAsInt(), 1, 1).toString(),
                            LocalDate.of(year.getAsInt(), 12, 31).toString())
                    : repository.findActive(null, null);
            List<InternalTransferView> views = new ArrayList<>();
            for (ActiveMatchRow row : rows) {
                Optional<MovementView> outflow = mapper.toView(repository.findLiveSources(row.outflowMovementId()));
                Optional<MovementView> inflow = mapper.toView(repository.findLiveSources(row.inflowMovementId()));
                if (outflow.isPresent() && inflow.isPresent()) {
                    views.add(new InternalTransferView(UUID.fromString(row.matchId()), outflow.get(),
                            inflow.get()));
                }
            }
            return views;
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public boolean exists(UUID matchId) {
        try (Connection connection = database.connect()) {
            return new TransferMatchRepository(connection).activeExists(matchId);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
