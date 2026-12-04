package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.mapper.DocumentMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.repository.DocumentRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/** SQLite implementation of {@link DocumentQueryPort}. One connection per call. */
public final class DocumentQueryAdapter implements DocumentQueryPort {

    private final SqliteDatabase database;
    private final DocumentMapper mapper = new DocumentMapper();

    public DocumentQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<DocumentOverview> findRejected() {
        try (Connection connection = database.connect()) {
            DocumentRepository documents = new DocumentRepository(connection);
            return documents.findRejected().stream()
                    .map(rejected -> mapper.toOverview(
                            rejected.document(), rejected.code(), documents.findParams(rejected.issueId())))
                    .toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
