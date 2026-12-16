package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter;

import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.repository.TaxEntryRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.row.TaxEntryRecord;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link TaxEntryCommandPort}. One handle per call. */
public final class TaxEntryCommandAdapter implements TaxEntryCommandPort {

    private final SqliteDatabase database;

    public TaxEntryCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void save(TaxEntry entry, Instant at) {
        database.jdbi().useHandle(handle -> new TaxEntryRepository(handle).insert(new TaxEntryRecord(entry.id().toString(), entry.year(),
                    entry.block().name(), entry.concept(), entry.amount().amount().toPlainString(),
                    entry.amount().currency().getCurrencyCode(), entry.reference()), at));
    }

    @Override
    public void update(TaxEntry entry, Instant at) {
        database.jdbi().useHandle(handle -> new TaxEntryRepository(handle).update(new TaxEntryRecord(entry.id().toString(), entry.year(),
                    entry.block().name(), entry.concept(), entry.amount().amount().toPlainString(),
                    entry.amount().currency().getCurrencyCode(), entry.reference()), at));
    }

    @Override
    public void remove(UUID entryId, Instant at) {
        database.jdbi().useHandle(handle -> new TaxEntryRepository(handle).softDelete(entryId.toString(), at));
    }
}
