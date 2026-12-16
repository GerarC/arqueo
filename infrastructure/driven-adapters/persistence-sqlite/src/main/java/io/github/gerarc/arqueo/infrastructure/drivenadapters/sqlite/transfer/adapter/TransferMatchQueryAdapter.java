package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferPair;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.mapper.TransferMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.repository.TransferMatchRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.ActiveMatchRow;

import java.time.LocalDate;
import java.util.*;

/** SQLite implementation of {@link TransferMatchQueryPort}. One handle per call. */
public final class TransferMatchQueryAdapter implements TransferMatchQueryPort {

    private final SqliteDatabase database;
    private final TransferMapper mapper = new TransferMapper();

    public TransferMatchQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<TransferCandidate> findUnmatchedCandidates() {
        return database.jdbi().withHandle(handle -> new TransferMatchRepository(handle).findUnmatchedCandidates().stream()
                    .map(mapper::toCandidate).toList());
    }

    @Override
    public Set<TransferPair> findExistingPairs() {
        return database.jdbi().withHandle(handle -> {
            Set<TransferPair> pairs = new HashSet<>();
            new TransferMatchRepository(handle).findAllPairs()
                    .forEach(ids -> pairs.add(mapper.toPair(ids[0], ids[1])));
            return pairs;
        });
    }

    @Override
    public List<InternalTransferView> findActive(OptionalInt year) {
        return database.jdbi().withHandle(handle -> {
            TransferMatchRepository repository = new TransferMatchRepository(handle);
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
        });
    }

    @Override
    public boolean exists(UUID matchId) {
        return database.jdbi().withHandle(handle -> new TransferMatchRepository(handle).activeExists(matchId));
    }
}
