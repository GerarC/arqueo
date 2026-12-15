package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.ArqueoComposition;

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

    public static ClassificationPresenters create(ArqueoComposition composition, Executor background, Executor ui) {
        return new ClassificationPresenters(
                new ListClassificationRulesPresenter(composition.listClassificationRules(), background, ui),
                new CreateClassificationRulePresenter(composition.createClassificationRule(), background, ui),
                new UpdateClassificationRulePresenter(composition.updateClassificationRule(), background, ui),
                new DeleteClassificationRulePresenter(composition.deleteClassificationRule(), background, ui),
                new ReorderClassificationRulesPresenter(composition.reorderClassificationRules(), background, ui),
                new ApplyClassificationRulesPresenter(composition.applyClassificationRules(), background, ui),
                new ListCategoriesPresenter(composition.listCategories(), background, ui),
                new CreateCategoryPresenter(composition.createCategory(), background, ui),
                new ClassifyMovementPresenter(composition.classifyMovement(), background, ui),
                new ListUnclassifiedMovementsPresenter(composition.listUnclassifiedMovements(), background, ui));
    }
}
