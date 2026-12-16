package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.repository;

import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.model.BudgetRow;

import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

/** SQL of the {@code budget} table. */
public final class BudgetRepository {

    private static final String COLUMNS =
            "SELECT id, category_id, currency, monthly_cap FROM budget WHERE deleted_at IS NULL";

    private final Handle handle;

    public BudgetRepository(Handle handle) {
        this.handle = handle;
    }

    public void insert(Budget budget, Instant at) {
        String now = at.toString();
        handle.execute("INSERT INTO budget (id, category_id, currency, monthly_cap, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, 1)", budget.id(), budget.categoryId(), budget.monthlyCap().currency().getCurrencyCode(), budget.monthlyCap().amount(), now, now);
    }

    /** Replaces the cap, version + 1. */
    public void update(Budget budget, Instant at) {
        handle.execute("UPDATE budget SET monthly_cap = ?, updated_at = ?, version = version + 1"
                        + " WHERE id = ? AND deleted_at IS NULL", budget.monthlyCap().amount(), at.toString(), budget.id());
    }

    /** Soft-deletes the budget; the number of rows changed. */
    public int delete(UUID id, Instant at) {
        String now = at.toString();
        return handle.execute("UPDATE budget SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE id = ? AND deleted_at IS NULL", now, now, id);
    }

    public List<BudgetRow> findByCategory(UUID categoryId, Currency currency) {
        return handle.select(COLUMNS + " AND category_id = ? AND currency = ?", categoryId, currency.getCurrencyCode()).map((rs, ctx) -> row(rs)).list();
    }

    public List<BudgetRow> findAll(Currency currency) {
        return handle.select(COLUMNS + " AND currency = ? ORDER BY created_at, id", currency.getCurrencyCode()).map((rs, ctx) -> row(rs)).list();
    }

    private static BudgetRow row(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new BudgetRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4));
    }
}
