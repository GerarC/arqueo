package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsSection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiMenuEntry;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ClassifyMovementServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CreateCategoryServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CreateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.DeleteClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListUnclassifiedMovementsServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ReorderClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.UpdateClassificationRuleServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationErrors;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter.ClassificationPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;

import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationUiModuleConstants.ACTION;

/** The classification window (rules and categories): an action other parts of the window can run. */
public final class ClassificationUiModule implements UiModule {
    private final UiContext ui;

    private final ClassificationController window;
    private final UiHost host;

    public ClassificationUiModule(ListClassificationRulesServicePort listRules, CreateClassificationRuleServicePort createRule, UpdateClassificationRuleServicePort updateRule, DeleteClassificationRuleServicePort deleteRule, ReorderClassificationRulesServicePort reorderRules, ApplyClassificationRulesServicePort applyRules, ListCategoriesServicePort listCategories, CreateCategoryServicePort createCategory, ClassifyMovementServicePort classifyMovement, ListUnclassifiedMovementsServicePort listUnclassified, UiContext ui) {
        this.ui = ui;
        ClassificationPresenters presenters = ClassificationPresenters.create(listRules, createRule, updateRule, deleteRule, reorderRules, applyRules, listCategories, createCategory, classifyMovement, listUnclassified,
                ui.background(), ui.writer(), ui.ui());
        this.window = new ClassificationController(ui.messages(), ui.labels(), presenters,
                new ClassificationMapper(ui.messages(), ui.formats(), ui.labels(), ui.categoryNames(), ui.accountLabel()),
                new ClassificationErrors(ui.messages()), ui.categoryNames(), ui.host()::owner);
        this.host = ui.host();
        window.onChanged(host::dataChanged);
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of();
    }

    @Override
    public Map<String, Runnable> actions() {
        return Map.of(ACTION, window::open);
    }

    @Override
    public List<UiMenuEntry> toolsMenu() {
        return List.of(new UiMenuEntry(20, ui.messages().get("classification.action.open"), window::open));
    }

    @Override
    public List<UiSettingsSection> settingsSections() {
        return List.of(new UiSettingsSection(50, ui.messages().get("settings.classification.title"), () -> {
            Button open = new Button(ui.messages().get("classification.action.open"));
            open.setOnAction(event -> window.open());
            return new VBox(8, open, new MutedLabel(ui.messages().get("settings.classification.note"), true));
        }));
    }

    @Override
    public void start() {
        window.loadCategories(host::dataChanged);
    }

    @Override
    public void load(UiScope scope) {
    }
}
