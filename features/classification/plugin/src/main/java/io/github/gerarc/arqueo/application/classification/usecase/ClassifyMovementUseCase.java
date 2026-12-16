package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ClassifyMovementServicePort;
import io.github.gerarc.arqueo.domain.classification.exception.CategoryNotFoundException;
import io.github.gerarc.arqueo.domain.classification.exception.ClassificationMovementNotFoundException;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationOrigin;
import io.github.gerarc.arqueo.domain.classification.model.ClassifyMovementCommand;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;
import java.util.Optional;

/**
 * Sets or clears the classification the user gives to one movement. A manual classification wins over every rule;
 * clearing it lets the rules decide again, so the rules are applied afterwards.
 */
public final class ClassifyMovementUseCase implements ClassifyMovementServicePort {

    private final System.Logger log = System.getLogger(ClassifyMovementUseCase.class.getName());

    private final MovementClassificationCommandPort commands;
    private final MovementClassificationQueryPort queries;
    private final CategoryQueryPort categories;
    private final ApplyClassificationRulesServicePort apply;
    private final ClockPort clock;

    public ClassifyMovementUseCase(MovementClassificationCommandPort commands, MovementClassificationQueryPort queries,
            CategoryQueryPort categories, ApplyClassificationRulesServicePort apply, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void classifyMovement(ClassifyMovementCommand command) {
        if (!queries.movementExists(command.movementId())) {
            throw new ClassificationMovementNotFoundException(command.movementId());
        }
        log.log(System.Logger.Level.DEBUG, "Classifying movement {0} (clear: {1})", command.movementId(),
                command.clears());
        boolean byPlugin = command.origin() == ClassificationOrigin.PLUGIN;
        if (command.clears()) {
            if (byPlugin) {
                commands.clearPlugin(command.movementId(), clock.now());
            } else {
                commands.clearManual(command.movementId(), clock.now());
            }
            apply.applyClassificationRules();
            return;
        }
        if (command.categoryId().isPresent() && !categories.exists(command.categoryId().get())) {
            throw new CategoryNotFoundException(command.categoryId().get());
        }
        MovementClassification classification = new MovementClassification(command.movementId(), command.type(),
                command.categoryId(), command.origin(), Optional.empty());
        if (byPlugin) {
            commands.savePlugin(classification, clock.now());
        } else {
            commands.saveManual(classification, clock.now());
        }
    }
}
