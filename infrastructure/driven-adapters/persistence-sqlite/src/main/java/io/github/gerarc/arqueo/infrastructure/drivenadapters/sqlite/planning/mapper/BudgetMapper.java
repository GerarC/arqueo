package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.mapper;

import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.model.BudgetRow;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

/** Maps budget rows to the domain. */
public final class BudgetMapper {

    public Budget toBudget(BudgetRow row) {
        return new Budget(UUID.fromString(row.id()), UUID.fromString(row.categoryId()),
                new Money(new BigDecimal(row.monthlyCap()), Currency.getInstance(row.currency())));
    }
}
