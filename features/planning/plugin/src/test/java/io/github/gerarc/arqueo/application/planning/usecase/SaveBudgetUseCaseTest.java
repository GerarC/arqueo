package io.github.gerarc.arqueo.application.planning.usecase;

import io.github.gerarc.arqueo.domain.classification.exception.CategoryNotFoundException;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.planning.exception.BudgetNotFoundException;
import io.github.gerarc.arqueo.domain.planning.exception.InvalidBudgetException;
import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.model.SaveBudgetCommand;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetCommandPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Validation and create-or-change behaviour of saving a budget. */
class SaveBudgetUseCaseTest {

    private static final Instant NOW = Instant.parse("2031-03-01T10:00:00Z");
    private static final Category FOOD = new Category(UUID.randomUUID(), Optional.empty(), Optional.of("Food"),
            CategoryKind.EXPENSE, false);
    private static final Category SALARY = new Category(UUID.randomUUID(), Optional.empty(), Optional.of("Pay"),
            CategoryKind.INCOME, false);

    private final List<Budget> stored = new ArrayList<>();
    private final BudgetCommandPort commands = new BudgetCommandPort() {
        @Override
        public Optional<Budget> findByCategory(UUID categoryId, Currency currency) {
            return stored.stream().filter(b -> b.categoryId().equals(categoryId)
                    && b.monthlyCap().currency().equals(currency)).findFirst();
        }

        @Override
        public void insert(Budget budget, Instant at) {
            stored.add(budget);
        }

        @Override
        public void update(Budget budget, Instant at) {
            stored.replaceAll(b -> b.id().equals(budget.id()) ? budget : b);
        }

        @Override
        public boolean delete(UUID budgetId, Instant at) {
            return stored.removeIf(b -> b.id().equals(budgetId));
        }
    };
    private final CategoryQueryPort categories = new CategoryQueryPort() {
        @Override
        public List<Category> findAll() {
            return List.of(FOOD, SALARY);
        }

        @Override
        public boolean exists(UUID categoryId) {
            return findAll().stream().anyMatch(c -> c.id().equals(categoryId));
        }

        @Override
        public boolean anyBuiltinEverStored() {
            return false;
        }
    };
    private final SaveBudgetUseCase save = new SaveBudgetUseCase(commands, categories::findAll, () -> NOW);

    @Test
    void savingTwiceForTheSameCategoryAndCurrencyChangesTheCapInsteadOfAddingAnother() {
        Budget first = save.saveBudget(new SaveBudgetCommand(FOOD.id(), Money.of("1000", "COP")));
        Budget second = save.saveBudget(new SaveBudgetCommand(FOOD.id(), Money.of("1500", "COP")));

        assertThat(second.id()).isEqualTo(first.id());
        assertThat(stored).singleElement().satisfies(
                budget -> assertThat(budget.monthlyCap().amount()).isEqualByComparingTo("1500"));
    }

    @Test
    void theSameCategoryInAnotherCurrencyIsAnotherBudget() {
        save.saveBudget(new SaveBudgetCommand(FOOD.id(), Money.of("1000", "COP")));
        save.saveBudget(new SaveBudgetCommand(FOOD.id(), Money.of("50", "USD")));

        assertThat(stored).hasSize(2);
    }

    @Test
    void aCapThatIsZeroOrNegativeIsRejected() {
        assertThatThrownBy(() -> save.saveBudget(new SaveBudgetCommand(FOOD.id(), Money.of("0", "COP"))))
                .isInstanceOf(InvalidBudgetException.class);
        assertThatThrownBy(() -> save.saveBudget(new SaveBudgetCommand(FOOD.id(), Money.of("-5", "COP"))))
                .isInstanceOf(InvalidBudgetException.class);
    }

    @Test
    void onlyExpenseCategoriesCanHaveABudgetAndTheCategoryMustExist() {
        assertThatThrownBy(() -> save.saveBudget(new SaveBudgetCommand(SALARY.id(), Money.of("10", "COP"))))
                .isInstanceOf(InvalidBudgetException.class);
        assertThatThrownBy(() -> save.saveBudget(new SaveBudgetCommand(UUID.randomUUID(), Money.of("10", "COP"))))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void deletingAnUnknownBudgetIsReported() {
        DeleteBudgetUseCase delete = new DeleteBudgetUseCase(commands, () -> NOW);
        Budget budget = save.saveBudget(new SaveBudgetCommand(FOOD.id(), Money.of("1000", "COP")));

        delete.deleteBudget(budget.id());

        assertThat(stored).isEmpty();
        assertThatThrownBy(() -> delete.deleteBudget(budget.id())).isInstanceOf(BudgetNotFoundException.class);
    }
}
