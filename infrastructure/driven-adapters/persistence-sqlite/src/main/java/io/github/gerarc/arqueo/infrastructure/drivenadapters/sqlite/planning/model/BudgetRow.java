package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.model;

/** A row of the budget table. */
public record BudgetRow(String id, String categoryId, String currency, String monthlyCap) {
}
