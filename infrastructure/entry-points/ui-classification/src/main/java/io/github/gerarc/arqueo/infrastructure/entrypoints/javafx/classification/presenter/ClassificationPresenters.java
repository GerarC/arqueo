package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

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

import java.util.concurrent.Executor;

/** The presenters of the classification window and of the category names, created together. */
public record ClassificationPresenters(
        ListClassificationRulesPresenter listRules,
        CreateClassificationRulePresenter createRule,
        UpdateClassificationRulePresenter updateRule,
        DeleteClassificationRulePresenter deleteRule,
        ReorderClassificationRulesPresenter reorderRules,
        ApplyClassificationRulesPresenter applyRules,
        ListCategoriesPresenter listCategories,
        CreateCategoryPresenter createCategory,
        ClassifyMovementPresenter classifyMovement,
        ListUnclassifiedMovementsPresenter listUnclassified) {

    public static ClassificationPresenters create(
            ListClassificationRulesServicePort listRulesPort,
            CreateClassificationRuleServicePort createRulePort,
            UpdateClassificationRuleServicePort updateRulePort,
            DeleteClassificationRuleServicePort deleteRulePort,
            ReorderClassificationRulesServicePort reorderRulesPort,
            ApplyClassificationRulesServicePort applyRulesPort,
            ListCategoriesServicePort listCategoriesPort,
            CreateCategoryServicePort createCategoryPort,
            ClassifyMovementServicePort classifyMovementPort,
            ListUnclassifiedMovementsServicePort listUnclassifiedPort,
            Executor background, Executor ui) {
        return new ClassificationPresenters(
                new ListClassificationRulesPresenter(listRulesPort, background, ui),
                new CreateClassificationRulePresenter(createRulePort, background, ui),
                new UpdateClassificationRulePresenter(updateRulePort, background, ui),
                new DeleteClassificationRulePresenter(deleteRulePort, background, ui),
                new ReorderClassificationRulesPresenter(reorderRulesPort, background, ui),
                new ApplyClassificationRulesPresenter(applyRulesPort, background, ui),
                new ListCategoriesPresenter(listCategoriesPort, background, ui),
                new CreateCategoryPresenter(createCategoryPort, background, ui),
                new ClassifyMovementPresenter(classifyMovementPort, background, ui),
                new ListUnclassifiedMovementsPresenter(listUnclassifiedPort, background, ui));
    }
}
