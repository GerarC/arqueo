package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.CategoryRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link CategoryQueryPort}. One connection per call. */
public final class CategoryQueryAdapter implements CategoryQueryPort {

    private final SqliteDatabase database;
    private final ClassificationMapper mapper = new ClassificationMapper();

    public CategoryQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<Category> findAll() {
        try (Connection connection = database.connect()) {
            return new CategoryRepository(connection).findAll().stream().map(mapper::toCategory).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public boolean exists(UUID categoryId) {
        try (Connection connection = database.connect()) {
            return new CategoryRepository(connection).exists(categoryId.toString());
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public boolean anyBuiltinEverStored() {
        try (Connection connection = database.connect()) {
            return new CategoryRepository(connection).anyBuiltinEverStored();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}