package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.application.classification.utils.constants.DefaultClassification;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.SeedDefaultClassificationServicePort;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.DefaultClassificationCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;

/**
 * Inserts the predefined categories and rules once. The marker that it was done is the presence of a predefined
 * category, even a deleted one, so what the user deleted later is never put back. The rules are applied after the
 * insert so the movements already stored are classified.
 */
public final class SeedDefaultClassificationUseCase implements SeedDefaultClassificationServicePort {

    private final System.Logger log = System.getLogger(SeedDefaultClassificationUseCase.class.getName());

    private final CategoryQueryPort categories;
    private final DefaultClassificationCommandPort defaults;
    private final ApplyClassificationRulesServicePort apply;
    private final ClockPort clock;

    public SeedDefaultClassificationUseCase(CategoryQueryPort categories, DefaultClassificationCommandPort defaults,
            ApplyClassificationRulesServicePort apply, ClockPort clock) {
        this.categories = Objects.requireNonNull(categories, "categories");
        this.defaults = Objects.requireNonNull(defaults, "defaults");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public boolean seedDefaultClassification() {
        if (categories.anyBuiltinEverStored()) {
            log.log(System.Logger.Level.INFO, "Default classification seeded: no");
            return false;
        }
        defaults.saveDefaults(DefaultClassification.categories(), DefaultClassification.rules(), clock.now());
        apply.applyClassificationRules();
        log.log(System.Logger.Level.INFO, "Default classification seeded: yes");
        return true;
    }
}
