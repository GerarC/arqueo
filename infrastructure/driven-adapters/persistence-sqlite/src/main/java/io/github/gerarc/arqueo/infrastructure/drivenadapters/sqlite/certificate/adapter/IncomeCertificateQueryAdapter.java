package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.adapter;

import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.repository.IncomeCertificateRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** SQLite implementation of {@link IncomeCertificateQueryPort}. One connection per call. */
public final class IncomeCertificateQueryAdapter implements IncomeCertificateQueryPort {

    private final SqliteDatabase database;

    public IncomeCertificateQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<IncomeCertificate> findByYear(int year) {
        try (Connection connection = database.connect()) {
            return new IncomeCertificateRepository(connection).findByYear(year).stream()
                    .map(row -> new IncomeCertificate(row.fileSha256(), row.year(), LocalDate.parse(row.from()),
                            LocalDate.parse(row.to()), decode(row.boxes())))
                    .toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    static Map<Integer, BigDecimal> decode(String text) {
        Map<Integer, BigDecimal> boxes = new HashMap<>();
        if (!text.isEmpty()) {
            for (String pair : text.split(";")) {
                String[] parts = pair.split("=", 2);
                boxes.put(Integer.parseInt(parts[0]), new BigDecimal(parts[1]));
            }
        }
        return boxes;
    }
}
