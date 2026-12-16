package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.repository;

import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.row.IncomeCertificateRecord;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

/** Reads and writes the {@code income_certificate} table. */
public final class IncomeCertificateRepository {

    private final Handle handle;

    public IncomeCertificateRepository(Handle handle) {
        this.handle = handle;
    }

    public void insert(IncomeCertificateRecord row, Instant at) {
        handle.execute("INSERT INTO income_certificate (id, document_sha256, year, period_from, period_to, boxes, created_at,"
                        + " updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)", row.id(), row.fileSha256(), row.year(), row.from(), row.to(), row.boxes(), at.toString(), at.toString());
    }

    /** Retires every live row read from the file. */
    public void softDeleteByHash(String fileSha256, Instant at) {
        handle.execute("UPDATE income_certificate SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE document_sha256 = ? AND deleted_at IS NULL", at.toString(), at.toString(), fileSha256);
    }

    public List<IncomeCertificateRecord> findByYear(int year) {
        return handle.select("SELECT id, document_sha256, year, period_from, period_to, boxes FROM income_certificate"
                        + " WHERE year = ? AND deleted_at IS NULL ORDER BY created_at, rowid", year).map((rs, ctx) -> row(rs)).list();
    }

    private static IncomeCertificateRecord row(ResultSet rs) throws SQLException {
        return new IncomeCertificateRecord(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4),
                rs.getString(5), rs.getString(6));
    }
}
