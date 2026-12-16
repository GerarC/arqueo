package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.adapter;

import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.mapper.BudgetMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.repository.BudgetRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.time.Instant;
import java.util.Currency;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** SQLite implementation of {@link BudgetCommandPort}. One handle per call. */
public final class BudgetCommandAdapter implements BudgetCommandPort {

    private final SqliteDatabase database;
    private final BudgetMapper mapper = new BudgetMapper();

    public BudgetCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public Optional<Budget> findByCategory(UUID categoryId, Currency currency) {
        return database.jdbi().withHandle(handle -> new BudgetRepository(handle).findByCategory(categoryId, currency).stream()
                    .map(mapper::toBudget).findFirst());
    }

    @Override
    public void insert(Budget budget, Instant at) {
        database.jdbi().useHandle(handle -> new BudgetRepository(handle).insert(budget, at));
    }

    @Override
    public void update(Budget budget, Instant at) {
        database.jdbi().useHandle(handle -> new BudgetRepository(handle).update(budget, at));
    }

    @Override
    public boolean delete(UUID budgetId, Instant at) {
        return database.jdbi().withHandle(handle -> new BudgetRepository(handle).delete(budgetId, at) > 0);
    }
}
