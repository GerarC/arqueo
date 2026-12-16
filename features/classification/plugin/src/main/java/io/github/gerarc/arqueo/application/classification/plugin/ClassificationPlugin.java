package io.github.gerarc.arqueo.application.classification.plugin;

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
import io.github.gerarc.arqueo.application.classification.utils.CategoryEntitySource;
import io.github.gerarc.arqueo.application.classification.utils.CategoryWriter;
import io.github.gerarc.arqueo.application.classification.utils.RuleEntitySource;
import io.github.gerarc.arqueo.application.classification.utils.RuleWriter;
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
import io.github.gerarc.arqueo.domain.classification.spi.CategoryCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.DefaultClassificationCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_WRITER;

/** System plugin "classification": builds the use cases of the feature and offers them as services. */
public final class ClassificationPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("classification", "1", "Classification").requiring("events", "persistence");
    }

    @Override
    public void start(PluginContext context) {
        ClassificationRuleQueryPort classificationRuleQueryPort = context.service(ClassificationRuleQueryPort.class);
        MovementClassificationQueryPort movementClassificationQueryPort = context.service(MovementClassificationQueryPort.class);
        MovementClassificationCommandPort movementClassificationCommandPort = context.service(MovementClassificationCommandPort.class);
        ClockPort clockPort = context.service(ClockPort.class);
        EventPublisherPort eventPublisherPort = context.service(EventPublisherPort.class);
        ApplyClassificationRulesServicePort applyClassificationRulesServicePort = new ApplyClassificationRulesUseCase(classificationRuleQueryPort, movementClassificationQueryPort, movementClassificationCommandPort, clockPort, eventPublisherPort);
        context.provide(ApplyClassificationRulesServicePort.class, applyClassificationRulesServicePort);
        CategoryQueryPort categoryQueryPort = context.service(CategoryQueryPort.class);
        ClassifyMovementServicePort classifyMovementServicePort = new ClassifyMovementUseCase(movementClassificationCommandPort, movementClassificationQueryPort, categoryQueryPort, applyClassificationRulesServicePort, clockPort);
        context.provide(ClassifyMovementServicePort.class, classifyMovementServicePort);
        CategoryCommandPort categoryCommandPort = context.service(CategoryCommandPort.class);
        CreateCategoryServicePort createCategoryServicePort = new CreateCategoryUseCase(categoryCommandPort, clockPort);
        context.provide(CreateCategoryServicePort.class, createCategoryServicePort);
        ClassificationRuleCommandPort classificationRuleCommandPort = context.service(ClassificationRuleCommandPort.class);
        CreateClassificationRuleServicePort createClassificationRuleServicePort = new CreateClassificationRuleUseCase(classificationRuleCommandPort, classificationRuleQueryPort, categoryQueryPort, applyClassificationRulesServicePort, clockPort);
        context.provide(CreateClassificationRuleServicePort.class, createClassificationRuleServicePort);
        UpdateClassificationRuleServicePort updateClassificationRuleServicePort = new UpdateClassificationRuleUseCase(classificationRuleCommandPort, classificationRuleQueryPort, categoryQueryPort, applyClassificationRulesServicePort, clockPort);
        context.provide(UpdateClassificationRuleServicePort.class, updateClassificationRuleServicePort);
        DeleteClassificationRuleServicePort deleteClassificationRuleServicePort = new DeleteClassificationRuleUseCase(classificationRuleCommandPort, classificationRuleQueryPort, applyClassificationRulesServicePort, clockPort);
        context.provide(DeleteClassificationRuleServicePort.class, deleteClassificationRuleServicePort);
        ReorderClassificationRulesServicePort reorderClassificationRulesServicePort = new ReorderClassificationRulesUseCase(classificationRuleCommandPort, classificationRuleQueryPort, applyClassificationRulesServicePort, clockPort);
        context.provide(ReorderClassificationRulesServicePort.class, reorderClassificationRulesServicePort);
        ListClassificationRulesServicePort listClassificationRulesServicePort = new ListClassificationRulesUseCase(classificationRuleQueryPort);
        context.provide(ListClassificationRulesServicePort.class, listClassificationRulesServicePort);
        ListCategoriesServicePort listCategoriesServicePort = new ListCategoriesUseCase(categoryQueryPort);
        context.provide(ListCategoriesServicePort.class, listCategoriesServicePort);
        ListUnclassifiedMovementsServicePort listUnclassifiedMovementsServicePort = new ListUnclassifiedMovementsUseCase(movementClassificationQueryPort);
        context.provide(ListUnclassifiedMovementsServicePort.class, listUnclassifiedMovementsServicePort);
        GetClassificationSummaryServicePort getClassificationSummaryServicePort = new GetClassificationSummaryUseCase(movementClassificationQueryPort);
        context.provide(GetClassificationSummaryServicePort.class, getClassificationSummaryServicePort);
        DefaultClassificationCommandPort defaultClassificationCommandPort = context.service(DefaultClassificationCommandPort.class);
        SeedDefaultClassificationServicePort seedDefaultClassificationServicePort = new SeedDefaultClassificationUseCase(categoryQueryPort, defaultClassificationCommandPort, applyClassificationRulesServicePort, clockPort);
        context.provide(SeedDefaultClassificationServicePort.class, seedDefaultClassificationServicePort);
        context.contribute(ENTITY_SOURCE, new CategoryEntitySource(listCategoriesServicePort));
        context.contribute(ENTITY_SOURCE, new RuleEntitySource(listClassificationRulesServicePort));
        context.contribute(ENTITY_WRITER, new CategoryWriter(createCategoryServicePort, listCategoriesServicePort));
        context.contribute(ENTITY_WRITER, new RuleWriter(createClassificationRuleServicePort, updateClassificationRuleServicePort, deleteClassificationRuleServicePort, listClassificationRulesServicePort));
        // The predefined categories and rules are inserted once, the first time this database is opened.
        seedDefaultClassificationServicePort.seedDefaultClassification();
    }
}
