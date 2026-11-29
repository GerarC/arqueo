package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.row.ClassificationRows.CategoryRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import java.sql.Connection;
import java.time.Instant;
import java.util.List;

/** SQL of the {@code category} table. */
public final class CategoryRepository {

    private final Connection connection;

    public CategoryRepository(Connection connection) {
        this.connection = connection;
    }

    /** Inserts a category (version 1). */
    public void insert(Category category, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "INSERT INTO category (id, key, name, kind, builtin, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, 1)",
                category.id(), category.key().orElse(null), category.name().orElse(null), category.kind(),
                category.builtin() ? 1 : 0, now, now);
    }

    /** The live categories, predefined first (in the order they were inserted), then the user's by name. */
    public List<CategoryRow> findAll() {
        return Jdbc.query(connection,
                "SELECT id, key, name, kind, builtin FROM category WHERE deleted_at IS NULL"
                        + " ORDER BY builtin DESC, created_at, rowid",
                rs -> new CategoryRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getInt(5) != 0));
    }

    public boolean exists(String id) {
        return !Jdbc.query(connection, "SELECT 1 FROM category WHERE id = ? AND deleted_at IS NULL",
                rs -> rs.getInt(1), id).isEmpty();
    }

    /** Whether a predefined category row exists, deleted or not. */
    public boolean anyBuiltinEverStored() {
        return !Jdbc.query(connection, "SELECT 1 FROM category WHERE builtin = 1 LIMIT 1",
                rs -> rs.getInt(1)).isEmpty();
    }
}
