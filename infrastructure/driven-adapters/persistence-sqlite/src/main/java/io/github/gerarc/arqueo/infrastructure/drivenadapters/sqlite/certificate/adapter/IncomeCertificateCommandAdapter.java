package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.adapter;

import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.repository.IncomeCertificateRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.row.IncomeCertificateRecord;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/** SQLite implementation of {@link IncomeCertificateCommandPort}. One connection per call. */
public final class IncomeCertificateCommandAdapter implements IncomeCertificateCommandPort {

    private final SqliteDatabase database;

    public IncomeCertificateCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void save(IncomeCertificate certificate, Instant at) {
        try (Connection connection = database.connect()) {
            Jdbc.inTransaction(connection, () -> {
                IncomeCertificateRepository repository = new IncomeCertificateRepository(connection);
                repository.softDeleteByHash(certificate.fileSha256(), at);
                repository.insert(new IncomeCertificateRecord(UUID.randomUUID().toString(), certificate.fileSha256(),
                        certificate.year(), certificate.from().toString(), certificate.to().toString(),
                        encode(certificate.boxes())), at);
                return null;
            });
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    /** The boxes as "number=value" pairs joined by semicolons, in box order. */
    static String encode(Map<Integer, BigDecimal> boxes) {
        return new TreeMap<>(boxes).entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue().toPlainString()).collect(Collectors.joining(";"));
    }
}
