package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.adapter;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.CategoryCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThat;

/** Budgets survive the database; a deleted one disappears from reads and frees its category and currency. */
class BudgetAdapterTest {

    private static final Instant AT = Instant.parse("2031-01-01T10:00:00Z");
    private static final Currency COP = Currency.getInstance("COP");

    private Path directory;
    private BudgetCommandAdapter commands;
    private BudgetQueryAdapter queries;
    private UUID category;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        commands = new BudgetCommandAdapter(database);
        queries = new BudgetQueryAdapter(database);
        category = UUID.randomUUID();
        new CategoryCommandAdapter(database).insert(
                new Category(category, Optional.empty(), Optional.of("Food"), CategoryKind.EXPENSE, false), AT);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void aBudgetRoundTripsAndItsCapCanBeChanged() {
        Budget budget = new Budget(UUID.randomUUID(), category, Money.of("1000.50", "COP"));
        commands.insert(budget, AT);

        assertThat(queries.findAll(COP)).containsExactly(budget);
        assertThat(commands.findByCategory(category, COP)).contains(budget);

        Budget changed = new Budget(budget.id(), category, Money.of("2000", "COP"));
        commands.update(changed, AT.plusSeconds(1));

        assertThat(queries.findAll(COP)).singleElement().satisfies(
                read -> assertThat(read.monthlyCap().amount()).isEqualByComparingTo("2000"));
    }

    @Test
    void aDeletedBudgetIsGoneAndTheCategoryCanGetANewOne() {
        Budget budget = new Budget(UUID.randomUUID(), category, Money.of("1000", "COP"));
        commands.insert(budget, AT);

        assertThat(commands.delete(budget.id(), AT.plusSeconds(1))).isTrue();
        assertThat(commands.delete(budget.id(), AT.plusSeconds(2))).isFalse();
        assertThat(queries.findAll(COP)).isEmpty();

        commands.insert(new Budget(UUID.randomUUID(), category, Money.of("500", "COP")), AT.plusSeconds(3));
        assertThat(queries.findAll(COP)).hasSize(1);
    }
}
