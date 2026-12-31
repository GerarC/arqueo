package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationErrors;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.ClassificationTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter.ClassificationPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.organism.ToolWindow;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.component.organism.model.ToolWindowTexts;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationControllerConstants.HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationControllerConstants.WIDTH;

/**
 * The "Classification" window: the rules, the categories and the movements that still have no type or category. It
 * does not block the main window. Every change reports to {@link #onChanged} so the dashboard reloads what it shows.
 */
public final class ClassificationController {

    private final Messages messages;
    private final ClassificationPresenters presenters;
    private final ClassificationMapper mapper;
    private final ClassificationErrors errors;
    private final CategoryNames names;
    private final ToolWindow window;
    private final VBox messageSlot = new VBox();
    private final RulesTab rulesTab;
    private final CategoriesTab categoriesTab;
    private final UnclassifiedTab unclassifiedTab;
    private final Node unclassifiedNode;
    private Runnable onChanged = () -> { };

    public ClassificationController(Messages messages, EnumLabels labels, ClassificationPresenters presenters,
            ClassificationMapper mapper, ClassificationErrors errors, CategoryNames names, Supplier<Window> owner) {
        this.messages = messages;
        this.presenters = presenters;
        this.mapper = mapper;
        this.errors = errors;
        this.names = names;
        this.window = new ToolWindow(new ToolWindowTexts(messages.get("classification.window.title"),
                new FramedWindowTexts(messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close"))), owner, WIDTH, HEIGHT);
        ClassificationTabContext ctx = new ClassificationTabContext(messages, presenters, mapper, errors, names,
                this::showError, this::changed, () -> messageSlot.getChildren().clear(),
                () -> loadCategories(() -> { }), this::ensureOpen, () -> onChanged.run(), window::toast,
                window::stage);
        categoriesTab = new CategoriesTab(ctx);
        unclassifiedTab = new UnclassifiedTab(ctx, new ClassifyDialog(messages, labels, names), labels,
                this::createRuleFor, this::createRuleFrom);
        rulesTab = new RulesTab(ctx, new RuleDialog(messages, labels, names, mapper), unclassifiedTab::reload);
        unclassifiedNode = unclassifiedTab.node();
        window.header(messageSlot)
                .tab(messages.get("classification.tab.rules"), rulesTab.node())
                .tab(messages.get("classification.tab.categories"), categoriesTab.node())
                .tab(messages.get("classification.tab.unclassified"), unclassifiedNode);
    }

    /** Runs after a rule, a category or a classification changed (the effective classification may differ). */
    public void onChanged(Runnable listener) {
        this.onChanged = listener;
    }

    /** Loads the categories (their names are needed by the dashboard) and then runs the callback. */
    public void loadCategories(Runnable after) {
        presenters.listCategories().list(list -> {
            names.update(list);
            categoriesTab.setItems(mapper.categories(list));
            after.run();
        }, this::showError);
    }

    /** Opens the window (or brings it to the front) and loads everything. */
    public void open() {
        messageSlot.getChildren().clear();
        window.open();
        reloadAll();
    }

    /** Opens the window on the unclassified movements with this description. */
    public void openUnclassified(String description) {
        open();
        window.select(unclassifiedNode);
        unclassifiedTab.show(description);
    }

    /** Opens the window and, over it, the rule dialog prefilled for a movement that has no classification. */
    public void createRuleFor(UnclassifiedVm row) {
        rulesTab.createFor(row);
    }

    /** The rule dialog over a draft built from the filters of the unclassified tab. */
    private void createRuleFrom(ClassificationRuleDraft draft) {
        rulesTab.createFrom(draft);
    }

    private void ensureOpen() {
        if (!window.isShowing()) {
            window.open();
            reloadAll();
        }
    }

    private void reloadAll() {
        loadCategories(() -> {
            rulesTab.reload();
            unclassifiedTab.reload();
        });
    }

    /** A rule, a category assignment or a manual classification changed: refresh this window and the dashboard. */
    private void changed() {
        messageSlot.getChildren().clear();
        rulesTab.reload();
        unclassifiedTab.reload();
        onChanged.run();
    }

    private void showError(ErrorVm error) {
        messageSlot.getChildren().setAll(new Banner(Tone.DANGER, messages.get("classification.error",
                errors.describe(error)), null, null)
                .dismissible(() -> messageSlot.getChildren().clear()));
    }
}
