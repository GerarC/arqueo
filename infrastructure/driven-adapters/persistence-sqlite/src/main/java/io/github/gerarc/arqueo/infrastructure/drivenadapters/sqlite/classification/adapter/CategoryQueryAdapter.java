package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.CategoryRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link CategoryQueryPort}. One handle per call. */
public final class CategoryQueryAdapter implements CategoryQueryPort {

    private final SqliteDatabase database;
    private final ClassificationMapper mapper = new ClassificationMapper();

    public CategoryQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<Category> findAll() {
        return database.jdbi().withHandle(handle -> new CategoryRepository(handle).findAll().stream().map(mapper::toCategory).toList());
    }

    @Override
    public boolean exists(UUID categoryId) {
        return database.jdbi().withHandle(handle -> new CategoryRepository(handle).exists(categoryId.toString()));
    }

    @Override
    public boolean anyBuiltinEverStored() {
        return database.jdbi().withHandle(handle -> new CategoryRepository(handle).anyBuiltinEverStored());
    }
}