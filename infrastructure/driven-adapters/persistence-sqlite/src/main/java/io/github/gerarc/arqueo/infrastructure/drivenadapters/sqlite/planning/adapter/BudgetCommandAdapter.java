package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.adapter;

import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.mapper.BudgetMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.repository.BudgetRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Currency;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** SQLite implementation of {@link BudgetCommandPort}. One connection per call. */
public final class BudgetCommandAdapter implements BudgetCommandPort {

    private final SqliteDatabase database;
    private final BudgetMapper mapper = new BudgetMapper();

    public BudgetCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public Optional<Budget> findByCategory(UUID categoryId, Currency currency) {
        try (Connection connection = database.connect()) {
            return new BudgetRepository(connection).findByCategory(categoryId, currency).stream()
                    .map(mapper::toBudget).findFirst();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void insert(Budget budget, Instant at) {
        try (Connection connection = database.connect()) {
            new BudgetRepository(connection).insert(budget, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void update(Budget budget, Instant at) {
        try (Connection connection = database.connect()) {
            new BudgetRepository(connection).update(budget, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public boolean delete(UUID budgetId, Instant at) {
        try (Connection connection = database.connect()) {
            return new BudgetRepository(connection).delete(budgetId, at) > 0;
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
