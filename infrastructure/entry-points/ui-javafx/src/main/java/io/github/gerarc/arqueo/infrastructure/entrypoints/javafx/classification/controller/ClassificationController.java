package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationControllerConstants.HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationControllerConstants.MAX_CATEGORY_NAME;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationControllerConstants.WIDTH;

import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.model.CreateCategoryCommand;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.classification.model.UpdateClassificationRuleCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationErrors;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.Submitter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter.ClassificationPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.CategoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.RuleVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.uikit.component.organism.FramedWindow;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

/**
 * The "Classification" window: the rules (add, edit, delete, move, enable), the categories and the movements that
 * still have no type or category. It does not block the main window. Every change reports to {@link #onChanged} so the
 * dashboard reloads what it shows.
 */
public final class ClassificationController {

    private final Messages messages;
    private final EnumLabels labels;
    private final ClassificationPresenters presenters;
    private final ClassificationMapper mapper;
    private final ClassificationErrors errors;
    private final CategoryNames names;
    private final Supplier<Window> owner;
    private final RuleDialog ruleDialog;
    private final ClassifyDialog classifyDialog;

    private final DataTable<RuleVm> rules = new DataTable<>();
    private final DataTable<CategoryVm> categories = new DataTable<>();
    private final DataTable<UnclassifiedVm> unclassified = new DataTable<>();
    private final VBox messageSlot = new VBox();
    private final ToastHost toasts = new ToastHost();
    private final Label unclassifiedCount = new Label();
    private Stage stage;
    private Runnable onChanged = () -> { };

    public ClassificationController(Messages messages, EnumLabels labels, ClassificationPresenters presenters,
            ClassificationMapper mapper, ClassificationErrors errors, CategoryNames names, Supplier<Window> owner) {
        this.messages = messages;
        this.labels = labels;
        this.presenters = presenters;
        this.mapper = mapper;
        this.errors = errors;
        this.names = names;
        this.owner = owner;
        this.ruleDialog = new RuleDialog(messages, labels, names, mapper);
        this.classifyDialog = new ClassifyDialog(messages, labels, names);

        rules.column(messages.get("classification.column.priority"), row -> String.valueOf(row.priority()),
                        ColumnOption.RIGHT)
                .column(messages.get("classification.column.pattern"), RuleVm::patternText)
                .column(messages.get("classification.column.mode"), RuleVm::modeText)
                .column(messages.get("classification.column.sign"), RuleVm::signText)
                .column(messages.get("classification.column.type"), RuleVm::typeText)
                .column(messages.get("classification.column.category"), RuleVm::categoryText)
                .nodeColumn(messages.get("classification.column.enabled"), this::enabledBox, null)
                .placeholder(messages.get("classification.rules.empty"), messages.get("classification.rules.hint"));
        categories.column(messages.get("classification.category.column.name"), CategoryVm::nameText)
                .column(messages.get("classification.category.column.kind"), CategoryVm::kindText)
                .column(messages.get("classification.category.column.origin"), CategoryVm::originText)
                .placeholder(messages.get("classification.category.empty"), "");
        unclassified.column(messages.get("classification.column.date"), UnclassifiedVm::dateText)
                .column(messages.get("classification.column.account"), UnclassifiedVm::accountLabel)
                .column(messages.get("classification.column.description"), UnclassifiedVm::description)
                .nodeColumn(messages.get("classification.column.amount"),
                        row -> new AmountLabel(row.amount(), ignored -> row.amountText()),
                        Comparator.comparing(UnclassifiedVm::amount), ColumnOption.RIGHT)
                .placeholder(messages.get("classification.unclassified.empty"),
                        messages.get("classification.unclassified.hint"));
    }

    /** Runs after a rule, a category or a classification changed (the effective classification may differ). */
    public void onChanged(Runnable listener) {
        this.onChanged = listener;
    }

    /** Loads the categories (their names are needed by the dashboard) and then runs the callback. */
    public void loadCategories(Runnable after) {
        presenters.listCategories().list(list -> {
            names.update(list);
            categories.setItems(mapper.categories(list));
            after.run();
        }, error -> showError(error));
    }

    /** Opens the window (or brings it to the front) and loads everything. */
    public void open() {
        if (stage == null) {
            stage = buildStage();
        }
        messageSlot.getChildren().clear();
        stage.show();
        stage.toFront();
        reloadAll();
    }

    /** Opens the window and, over it, the rule dialog prefilled for a movement that has no classification. */
    public void createRuleFor(UnclassifiedVm row) {
        ClassificationRuleDraft draft = new ClassificationRuleDraft(MatchMode.CONTAINS, row.description(),
                Optional.empty(), Optional.empty(), row.amount().signum() >= 0 ? RuleSign.IN : RuleSign.OUT,
                Optional.empty(), Optional.empty(), true);
        showRuleDialog(false, draft, this::createSubmitter);
    }

    private Stage buildStage() {
        TabPane tabs = new TabPane(
                new Tab(messages.get("classification.tab.rules"), rulesTab()),
                new Tab(messages.get("classification.tab.categories"), categoriesTab()),
                new Tab(messages.get("classification.tab.unclassified"), unclassifiedTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox content = new VBox(8, messageSlot, tabs);
        content.setPadding(new Insets(12));
        VBox.setVgrow(tabs, Priority.ALWAYS);
        StackPane root = new StackPane(content, toasts);
        StackPane.setAlignment(toasts, Pos.BOTTOM_RIGHT);

        Stage created = new Stage();
        Window parent = owner.get();
        if (parent != null) {
            created.initOwner(parent);
        }
        created.setTitle(messages.get("classification.window.title"));
        Scene scene = new Scene(FramedWindow.frame(created, created.getTitle(), root,
                new FramedWindowTexts(messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close"))), WIDTH, HEIGHT);
        // The window follows the application theme live.
        Theme.apply(scene);
        created.setScene(scene);
        return created;
    }

    // ------------------------------------------------------------------------------------ rules tab

    private Node rulesTab() {
        Label rule = new Label(messages.get("classification.rules.rule"));
        rule.setWrapText(true);
        rule.getStyleClass().add("uk-muted");
        Button add = new Button(messages.get("classification.button.add"));
        add.setOnAction(event -> addRule());
        Button edit = new Button(messages.get("classification.button.edit"));
        edit.setOnAction(event -> selectedRule().ifPresent(this::editRule));
        Button delete = new Button(messages.get("classification.button.delete"));
        delete.setOnAction(event -> selectedRule().ifPresent(this::deleteRule));
        Button up = new Button(messages.get("classification.button.moveUp"));
        up.setOnAction(event -> selectedRule().ifPresent(row -> move(row, -1)));
        Button down = new Button(messages.get("classification.button.moveDown"));
        down.setOnAction(event -> selectedRule().ifPresent(row -> move(row, 1)));
        Button apply = new Button(messages.get("classification.button.applyNow"));
        apply.setOnAction(event -> applyNow());
        for (Button button : List.of(edit, delete, up, down)) {
            button.disableProperty().bind(rules.selectedProperty().isNull());
        }
        HBox actions = new HBox(8, add, edit, delete, up, down, apply);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(8, rule, actions, rules);
        box.setPadding(new Insets(8, 0, 0, 0));
        VBox.setVgrow(rules, Priority.ALWAYS);
        return box;
    }

    private Optional<RuleVm> selectedRule() {
        return Optional.ofNullable(rules.selectedProperty().get());
    }

    private Node enabledBox(RuleVm row) {
        CheckBox box = new CheckBox();
        box.setSelected(row.enabled());
        box.setOnAction(event -> {
            ClassificationRule rule = row.rule();
            ClassificationRuleDraft draft = draftOf(rule, box.isSelected());
            presenters.updateRule().update(new UpdateClassificationRuleCommand(rule.id(), draft),
                    saved -> changed(),
                    error -> {
                        showError(error);
                        reloadRules();
                    });
        });
        return box;
    }

    private static ClassificationRuleDraft draftOf(ClassificationRule rule, boolean enabled) {
        return new ClassificationRuleDraft(rule.matchMode(), rule.pattern(), rule.accountKind(), rule.institution(),
                rule.sign(), rule.type(), rule.categoryId(), enabled);
    }

    private void addRule() {
        ClassificationRuleDraft draft = new ClassificationRuleDraft(MatchMode.CONTAINS, "", Optional.empty(),
                Optional.empty(), RuleSign.ANY, Optional.empty(), Optional.empty(), true);
        showRuleDialog(false, draft, this::createSubmitter);
    }

    private void editRule(RuleVm row) {
        ClassificationRule rule = row.rule();
        showRuleDialog(true, draftOf(rule, rule.enabled()), (draft, done, fail) ->
                presenters.updateRule().update(new UpdateClassificationRuleCommand(rule.id(), draft),
                        saved -> {
                            done.run();
                            changed();
                        },
                        error -> fail.accept(errors.describe(error))));
    }

    private void showRuleDialog(boolean editing, ClassificationRuleDraft draft, Submitter submitter) {
        if (stage == null) {
            stage = buildStage();
        }
        if (!stage.isShowing()) {
            stage.show();
            reloadAll();
        }
        ruleDialog.show(stage, editing, draft, submitter, this::applyNow);
    }

    private void createSubmitter(ClassificationRuleDraft draft, Runnable done, java.util.function.Consumer<String> fail) {
        presenters.createRule().create(draft,
                saved -> {
                    done.run();
                    changed();
                },
                error -> fail.accept(errors.describe(error)));
    }

    private void deleteRule(RuleVm row) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, messages.get("classification.rule.deleteConfirm",
                row.patternText()), ButtonType.OK, ButtonType.CANCEL);
        confirm.initOwner(stage);
        confirm.setHeaderText(null);
        DialogFrame.undecorate(confirm);
        if (confirm.showAndWait().filter(button -> button == ButtonType.OK).isEmpty()) {
            return;
        }
        presenters.deleteRule().delete(row.id(), id -> changed(), error -> {
            showError(error);
            reloadRules();
        });
    }

    private void move(RuleVm row, int delta) {
        List<UUID> order = new ArrayList<>(rules.tableView().getItems().stream().map(RuleVm::id).toList());
        int from = order.indexOf(row.id());
        int to = from + delta;
        if (from < 0 || to < 0 || to >= order.size()) {
            return;
        }
        Collections.swap(order, from, to);
        presenters.reorderRules().reorder(order, count -> {
            changed();
            rules.tableView().getSelectionModel().select(to);
        }, error -> {
            showError(error);
            reloadRules();
        });
    }

    private void applyNow() {
        presenters.applyRules().apply(result -> {
            toasts.show(messages.get("classification.applied", result.matched(), result.written(),
                    result.cleared()), Tone.SUCCESS);
            reloadUnclassified();
            onChanged.run();
        }, this::showError);
    }

    // ------------------------------------------------------------------------------------ categories tab

    private Node categoriesTab() {
        TextField name = new TextField();
        name.setPromptText(messages.get("classification.category.newName"));
        name.setTextFormatter(new javafx.scene.control.TextFormatter<String>(change ->
                change.getControlNewText().length() <= MAX_CATEGORY_NAME ? change : null));
        ComboBox<CategoryKind> kind = new ComboBox<>();
        kind.getItems().setAll(CategoryKind.values());
        kind.setConverter(new StringConverter<>() {
            @Override
            public String toString(CategoryKind value) {
                return value == null ? "" : mapper.kind(value);
            }

            @Override
            public CategoryKind fromString(String text) {
                return null;
            }
        });
        kind.setValue(CategoryKind.EXPENSE);
        Button create = new Button(messages.get("classification.category.create"));
        create.setOnAction(event -> presenters.createCategory().create(
                new CreateCategoryCommand(name.getText(), kind.getValue()),
                category -> {
                    name.clear();
                    messageSlot.getChildren().clear();
                    loadCategories(() -> { });
                },
                this::showError));
        Label note = new Label(messages.get("classification.category.note"));
        note.setWrapText(true);
        note.getStyleClass().add("uk-muted");
        HBox form = new HBox(8, name, kind, create);
        form.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(name, Priority.ALWAYS);
        VBox box = new VBox(8, note, form, categories);
        box.setPadding(new Insets(8, 0, 0, 0));
        VBox.setVgrow(categories, Priority.ALWAYS);
        return box;
    }

    // ------------------------------------------------------------------------------------ unclassified tab

    private Node unclassifiedTab() {
        Button classify = new Button(messages.get("classification.button.classify"));
        classify.setOnAction(event -> selectedUnclassified().ifPresent(this::classify));
        Button createRule = new Button(messages.get("classification.button.createRule"));
        createRule.setOnAction(event -> selectedUnclassified().ifPresent(this::createRuleFor));
        Button refresh = new Button(messages.get("classification.button.refresh"));
        refresh.setOnAction(event -> reloadUnclassified());
        classify.disableProperty().bind(unclassified.selectedProperty().isNull());
        createRule.disableProperty().bind(unclassified.selectedProperty().isNull());
        unclassifiedCount.getStyleClass().add("uk-muted");
        HBox actions = new HBox(8, classify, createRule, refresh, unclassifiedCount);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(8, actions, unclassified);
        box.setPadding(new Insets(8, 0, 0, 0));
        VBox.setVgrow(unclassified, Priority.ALWAYS);
        return box;
    }

    private Optional<UnclassifiedVm> selectedUnclassified() {
        return Optional.ofNullable(unclassified.selectedProperty().get());
    }

    private void classify(UnclassifiedVm row) {
        classifyDialog.show(stage, row).ifPresent(command ->
                presenters.classifyMovement().classify(command, id -> changed(), this::showError));
    }

    // ------------------------------------------------------------------------------------ loading

    private void reloadAll() {
        loadCategories(() -> {
            reloadRules();
            reloadUnclassified();
        });
    }

    private void reloadRules() {
        presenters.listRules().list(list -> rules.setItems(mapper.rules(list)), this::showError);
    }

    private void reloadUnclassified() {
        presenters.listUnclassified().list(list -> {
            unclassified.setItems(mapper.unclassified(list));
            unclassifiedCount.setText(messages.get("classification.unclassified.count", list.size()));
        }, this::showError);
    }

    /** A rule, a category assignment or a manual classification changed: refresh this window and the dashboard. */
    private void changed() {
        messageSlot.getChildren().clear();
        reloadRules();
        reloadUnclassified();
        onChanged.run();
    }

    private void showError(ErrorVm error) {
        messageSlot.getChildren().setAll(new Banner(Tone.DANGER, messages.get("classification.error",
                errors.describe(error)), null, null));
    }
}
