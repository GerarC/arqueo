package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.plugin;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller.ClassificationUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.domain.classification.api.ListClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CreateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.UpdateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.DeleteClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ReorderClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CreateCategoryServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ClassifyMovementServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListUnclassifiedMovementsServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** UI plugin "ui-classification": The classification window (rules and categories): an action other parts of the window can run. */
public final class UiClassificationPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-classification", "1", "Classification views").requiring("classification");
    }

    @Override
    public void start(PluginContext context) {
        ListClassificationRulesServicePort listRules = context.service(ListClassificationRulesServicePort.class);
        CreateClassificationRuleServicePort createRule = context.service(CreateClassificationRuleServicePort.class);
        UpdateClassificationRuleServicePort updateRule = context.service(UpdateClassificationRuleServicePort.class);
        DeleteClassificationRuleServicePort deleteRule = context.service(DeleteClassificationRuleServicePort.class);
        ReorderClassificationRulesServicePort reorderRules = context.service(ReorderClassificationRulesServicePort.class);
        ApplyClassificationRulesServicePort applyRules = context.service(ApplyClassificationRulesServicePort.class);
        ListCategoriesServicePort listCategories = context.service(ListCategoriesServicePort.class);
        CreateCategoryServicePort createCategory = context.service(CreateCategoryServicePort.class);
        ClassifyMovementServicePort classifyMovement = context.service(ClassifyMovementServicePort.class);
        ListUnclassifiedMovementsServicePort listUnclassified = context.service(ListUnclassifiedMovementsServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new ClassificationUiModule(listRules, createRule, updateRule, deleteRule, reorderRules, applyRules, listCategories, createCategory, classifyMovement, listUnclassified, ui));
    }
}
