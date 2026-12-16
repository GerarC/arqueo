package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.adapter;

import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.mapper.BudgetMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.repository.BudgetRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.util.Currency;
import java.util.List;
import java.util.Objects;

/** SQLite implementation of {@link BudgetQueryPort}. One handle per call. */
public final class BudgetQueryAdapter implements BudgetQueryPort {

    private final SqliteDatabase database;
    private final BudgetMapper mapper = new BudgetMapper();

    public BudgetQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<Budget> findAll(Currency currency) {
        return database.jdbi().withHandle(handle -> new BudgetRepository(handle).findAll(currency).stream().map(mapper::toBudget).toList());
    }
}
