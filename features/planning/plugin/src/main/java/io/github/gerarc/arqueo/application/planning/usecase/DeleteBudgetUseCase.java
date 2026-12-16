package io.github.gerarc.arqueo.application.planning.usecase;

import io.github.gerarc.arqueo.domain.planning.api.DeleteBudgetServicePort;
import io.github.gerarc.arqueo.domain.planning.exception.BudgetNotFoundException;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;
import java.util.UUID;

/** Deletes a budget (soft delete). */
public final class DeleteBudgetUseCase implements DeleteBudgetServicePort {

    private final BudgetCommandPort commands;
    private final ClockPort clock;

    public DeleteBudgetUseCase(BudgetCommandPort commands, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void deleteBudget(UUID budgetId) {
        Objects.requireNonNull(budgetId, "budgetId");
        if (!commands.delete(budgetId, clock.now())) {
            throw new BudgetNotFoundException(budgetId);
        }
    }
}
