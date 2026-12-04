package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.CategoryRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Objects;

/** SQLite implementation of {@link CategoryCommandPort}. One connection per call. */
public final class CategoryCommandAdapter implements CategoryCommandPort {

    private final SqliteDatabase database;

    public CategoryCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void insert(Category category, Instant at) {
        try (Connection connection = database.connect()) {
            new CategoryRepository(connection).insert(category, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}