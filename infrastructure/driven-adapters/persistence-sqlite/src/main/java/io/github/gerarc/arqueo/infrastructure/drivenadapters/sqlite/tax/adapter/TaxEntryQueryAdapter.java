package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.repository.TaxEntryRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link TaxEntryQueryPort}. One connection per call. */
public final class TaxEntryQueryAdapter implements TaxEntryQueryPort {

    private final SqliteDatabase database;

    public TaxEntryQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<TaxEntry> findByYear(int year) {
        try (Connection connection = database.connect()) {
            return new TaxEntryRepository(connection).findByYear(year).stream()
                    .map(row -> new TaxEntry(UUID.fromString(row.id()), row.year(), TaxEntryBlock.valueOf(row.block()),
                            row.concept(), new Money(new BigDecimal(row.amount()), Currency.getInstance(row.currency())),
                            row.reference()))
                    .toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
