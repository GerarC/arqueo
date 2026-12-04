package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.application.classification.utils.validations.ClassificationValidations;
import io.github.gerarc.arqueo.domain.classification.api.CreateCategoryServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CreateCategoryCommand;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;
import java.util.UUID;

/** Creates a category with a free-text name (rule 03: user-created categories are not translated). */
public final class CreateCategoryUseCase implements CreateCategoryServicePort {

    private final System.Logger log = System.getLogger(CreateCategoryUseCase.class.getName());

    private final CategoryCommandPort commands;
    private final ClockPort clock;

    public CreateCategoryUseCase(CategoryCommandPort commands, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public Category createCategory(CreateCategoryCommand command) {
        Category category = Category.custom(UUID.randomUUID(), ClassificationValidations.categoryName(command.name()),
                command.kind());
        commands.insert(category, clock.now());
        log.log(System.Logger.Level.DEBUG, "Category {0} created", category.id());
        return category;
    }
}
