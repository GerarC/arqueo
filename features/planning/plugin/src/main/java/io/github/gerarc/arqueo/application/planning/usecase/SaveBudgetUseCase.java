package io.github.gerarc.arqueo.application.planning.usecase;

import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.exception.CategoryNotFoundException;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.planning.api.SaveBudgetServicePort;
import io.github.gerarc.arqueo.domain.planning.exception.InvalidBudgetException;
import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.model.SaveBudgetCommand;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Sets the monthly cap of an expense category in a currency: creates the budget or changes the existing one. */
public final class SaveBudgetUseCase implements SaveBudgetServicePort {

    private final BudgetCommandPort commands;
    private final ListCategoriesServicePort categories;
    private final ClockPort clock;

    public SaveBudgetUseCase(BudgetCommandPort commands, ListCategoriesServicePort categories, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public Budget saveBudget(SaveBudgetCommand command) {
        Objects.requireNonNull(command, "command");
        if (command.monthlyCap().amount().signum() <= 0) {
            throw new InvalidBudgetException("capNotPositive");
        }
        Category category = categories.listCategories().stream()
                .filter(candidate -> candidate.id().equals(command.categoryId())).findFirst()
                .orElseThrow(() -> new CategoryNotFoundException(command.categoryId()));
        if (category.kind() != CategoryKind.EXPENSE) {
            throw new InvalidBudgetException("categoryNotExpense");
        }
        Optional<Budget> existing = commands.findByCategory(command.categoryId(), command.monthlyCap().currency());
        UUID id = existing.map(Budget::id).orElseGet(UUID::randomUUID);
        Budget budget = new Budget(id, command.categoryId(), command.monthlyCap());
        if (existing.isPresent()) {
            commands.update(budget, clock.now());
        } else {
            commands.insert(budget, clock.now());
        }
        return budget;
    }
}
