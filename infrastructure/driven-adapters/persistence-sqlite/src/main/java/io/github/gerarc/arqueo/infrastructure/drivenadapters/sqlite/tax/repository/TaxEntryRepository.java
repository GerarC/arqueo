package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.repository;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.row.TaxEntryRecord;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

/** Reads and writes the {@code tax_entry} table. */
public final class TaxEntryRepository {

    private final Connection connection;

    public TaxEntryRepository(Connection connection) {
        this.connection = connection;
    }

    public void insert(TaxEntryRecord row, Instant at) {
        Jdbc.update(connection,
                "INSERT INTO tax_entry (id, year, block, concept, amount, currency, reference, created_at, updated_at)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                row.id(), row.year(), row.block(), row.concept(), row.amount(), row.currency(), row.reference(),
                at.toString(), at.toString());
    }

    public void update(TaxEntryRecord row, Instant at) {
        Jdbc.update(connection,
                "UPDATE tax_entry SET year = ?, block = ?, concept = ?, amount = ?, currency = ?, reference = ?,"
                        + " updated_at = ?, version = version + 1 WHERE id = ? AND deleted_at IS NULL",
                row.year(), row.block(), row.concept(), row.amount(), row.currency(), row.reference(), at.toString(),
                row.id());
    }

    public void softDelete(String id, Instant at) {
        Jdbc.update(connection,
                "UPDATE tax_entry SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE id = ? AND deleted_at IS NULL",
                at.toString(), at.toString(), id);
    }

    public List<TaxEntryRecord> findByYear(int year) {
        return Jdbc.query(connection,
                "SELECT id, year, block, concept, amount, currency, reference FROM tax_entry"
                        + " WHERE year = ? AND deleted_at IS NULL ORDER BY created_at, rowid",
                TaxEntryRepository::row, year);
    }

    private static TaxEntryRecord row(ResultSet rs) throws SQLException {
        return new TaxEntryRecord(rs.getString(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getString(6), rs.getString(7));
    }
}
