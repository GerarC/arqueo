package io.github.gerarc.arqueo.application.classification.plugin;

import io.github.gerarc.arqueo.application.classification.usecase.FindPluginClassificationUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.FindManualClassificationUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.CheckMovementExistsUseCase;
import io.github.gerarc.arqueo.domain.classification.api.FindPluginClassificationServicePort;
import io.github.gerarc.arqueo.domain.classification.api.FindManualClassificationServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CheckMovementExistsServicePort;
import io.github.gerarc.arqueo.application.classification.service.impl.DefaultRuleDraftValidator;
import io.github.gerarc.arqueo.application.classification.service.RuleDraftValidator;
import io.github.gerarc.arqueo.application.classification.usecase.ApplyClassificationRulesUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ClassifyMovementUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.CreateCategoryUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.CreateClassificationRuleUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.DeleteClassificationRuleUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.GetClassificationSummaryUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ListCategoriesUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ListClassificationRulesUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ListUnclassifiedMovementsUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ReorderClassificationRulesUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.SeedDefaultClassificationUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.UpdateClassificationRuleUseCase;
import io.github.gerarc.arqueo.application.classification.extension.CategoryEntitySource;
import io.github.gerarc.arqueo.application.classification.extension.CategoryWriter;
import io.github.gerarc.arqueo.application.classification.extension.RuleEntitySource;
import io.github.gerarc.arqueo.application.classification.extension.RuleWriter;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ClassifyMovementServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CreateCategoryServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CreateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.DeleteClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.GetClassificationSummaryServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListUnclassifiedMovementsServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ReorderClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.SeedDefaultClassificationServicePort;
import io.github.gerarc.arqueo.domain.classification.api.UpdateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_WRITER;

/** System plugin "classification": builds the use cases of the feature and offers them as services. */
public final class ClassificationPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("classification", "1", "Classification");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(CheckMovementExistsServicePort.class)
                .with(CheckMovementExistsUseCase.class);
        registry.provide(FindManualClassificationServicePort.class)
                .with(FindManualClassificationUseCase.class);
        registry.provide(FindPluginClassificationServicePort.class)
                .with(FindPluginClassificationUseCase.class);
        registry.bind(RuleDraftValidator.class)
                .with(DefaultRuleDraftValidator.class);
        registry.provide(ApplyClassificationRulesServicePort.class)
                .with(ApplyClassificationRulesUseCase.class);
        registry.provide(ClassifyMovementServicePort.class)
                .with(ClassifyMovementUseCase.class);
        registry.provide(CreateCategoryServicePort.class)
                .with(CreateCategoryUseCase.class);
        registry.provide(CreateClassificationRuleServicePort.class)
                .with(CreateClassificationRuleUseCase.class);
        registry.provide(UpdateClassificationRuleServicePort.class)
                .with(UpdateClassificationRuleUseCase.class);
        registry.provide(DeleteClassificationRuleServicePort.class)
                .with(DeleteClassificationRuleUseCase.class);
        registry.provide(ReorderClassificationRulesServicePort.class)
                .with(ReorderClassificationRulesUseCase.class);
        registry.provide(ListClassificationRulesServicePort.class)
                .with(ListClassificationRulesUseCase.class);
        registry.provide(ListCategoriesServicePort.class)
                .with(ListCategoriesUseCase.class);
        registry.provide(ListUnclassifiedMovementsServicePort.class)
                .with(ListUnclassifiedMovementsUseCase.class);
        registry.provide(GetClassificationSummaryServicePort.class)
                .with(GetClassificationSummaryUseCase.class);
        registry.provide(SeedDefaultClassificationServicePort.class)
                .with(SeedDefaultClassificationUseCase.class);
        registry.contribute(ENTITY_SOURCE)
                .with(CategoryEntitySource.class);
        registry.contribute(ENTITY_SOURCE)
                .with(RuleEntitySource.class);
        registry.contribute(ENTITY_WRITER)
                .with(CategoryWriter.class);
        registry.contribute(ENTITY_WRITER)
                .with(RuleWriter.class);
        // The predefined categories and rules are inserted once, the first time this database is opened.
        registry.onStart(SeedDefaultClassificationServicePort.class,
                SeedDefaultClassificationServicePort::seedDefaultClassification);
    }
}
