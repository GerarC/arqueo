package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.classification.model.UpdateClassificationRuleCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.ClassificationTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.Submitter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.RuleVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The rules tab: the ordered rules with add, edit, delete, move, enable and "apply now". */
final class RulesTab {

    private final ClassificationTabContext ctx;
    private final RuleDialog ruleDialog;
    private final Runnable reloadUnclassified;
    private final DataTable<RuleVm> rules = new DataTable<>();

    RulesTab(ClassificationTabContext ctx, RuleDialog ruleDialog, Runnable reloadUnclassified) {
        this.ctx = ctx;
        this.ruleDialog = ruleDialog;
        this.reloadUnclassified = reloadUnclassified;
        var m = ctx.messages();
        rules.column(m.get("classification.column.priority"), row -> String.valueOf(row.priority()),
                        ColumnOption.RIGHT)
                .column(m.get("classification.column.pattern"), RuleVm::patternText)
                .column(m.get("classification.column.mode"), RuleVm::modeText)
                .column(m.get("classification.column.sign"), RuleVm::signText)
                .column(m.get("classification.column.type"), RuleVm::typeText)
                .column(m.get("classification.column.category"), RuleVm::categoryText)
                .column(m.get("classification.column.conditions"), RuleVm::conditionsText)
                .nodeColumn(m.get("classification.column.enabled"), this::enabledBox, null)
                .placeholder(m.get("classification.rules.empty"), m.get("classification.rules.hint"));
    }

    Node node() {
        var m = ctx.messages();
        Label rule = new Label(m.get("classification.rules.rule"));
        rule.setWrapText(true);
        rule.getStyleClass().add("uk-muted");
        Button add = new Button(m.get("classification.button.add"));
        add.setOnAction(event -> addRule());
        Button edit = new Button(m.get("classification.button.edit"));
        edit.setOnAction(event -> selected().ifPresent(this::editRule));
        Button delete = new Button(m.get("classification.button.delete"));
        delete.setOnAction(event -> selected().ifPresent(this::deleteRule));
        Button up = new Button(m.get("classification.button.moveUp"));
        up.setOnAction(event -> selected().ifPresent(row -> move(row, -1)));
        Button down = new Button(m.get("classification.button.moveDown"));
        down.setOnAction(event -> selected().ifPresent(row -> move(row, 1)));
        Button apply = new Button(m.get("classification.button.applyNow"));
        apply.setOnAction(event -> applyNow());
        for (Button button : List.of(edit, delete, up, down)) {
            button.disableProperty().bind(rules.selectedProperty().isNull());
        }
        HBox actions = new HBox(S, add, edit, delete, up, down, apply);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(S, rule, actions, rules);
        box.setPadding(new Insets(S, 0, 0, 0));
        VBox.setVgrow(rules, Priority.ALWAYS);
        return box;
    }

    void reload() {
        ctx.presenters().listRules().list(list -> rules.setItems(ctx.mapper().rules(list)), ctx.onError()::accept);
    }

    /** Opens the rule dialog prefilled for a movement that has no classification. */
    void createFor(UnclassifiedVm row) {
        ClassificationRuleDraft draft = new ClassificationRuleDraft(MatchMode.CONTAINS, row.description(),
                Optional.empty(), Optional.empty(), row.amount().signum() >= 0 ? RuleSign.IN : RuleSign.OUT,
                Optional.empty(), Optional.empty(), true);
        showRuleDialog(false, draft, this::createSubmitter);
    }

    private Optional<RuleVm> selected() {
        return Optional.ofNullable(rules.selectedProperty().get());
    }

    private Node enabledBox(RuleVm row) {
        CheckBox box = new CheckBox();
        box.setSelected(row.enabled());
        box.setOnAction(event -> {
            ClassificationRule rule = row.rule();
            ctx.presenters().updateRule().update(
                    new UpdateClassificationRuleCommand(rule.id(), draftOf(rule, box.isSelected())),
                    saved -> ctx.changed().run(),
                    error -> {
                        ctx.onError().accept(error);
                        reload();
                    });
        });
        return box;
    }

    private static ClassificationRuleDraft draftOf(ClassificationRule rule, boolean enabled) {
        return new ClassificationRuleDraft(rule.matchMode(), rule.pattern(), rule.accountKind(), rule.institution(),
                rule.sign(), rule.type(), rule.categoryId(), enabled, rule.minAmount(), rule.maxAmount(),
                rule.dayOfMonth());
    }

    private void addRule() {
        ClassificationRuleDraft draft = new ClassificationRuleDraft(MatchMode.CONTAINS, "", Optional.empty(),
                Optional.empty(), RuleSign.ANY, Optional.empty(), Optional.empty(), true);
        showRuleDialog(false, draft, this::createSubmitter);
    }

    private void editRule(RuleVm row) {
        ClassificationRule rule = row.rule();
        showRuleDialog(true, draftOf(rule, rule.enabled()), (draft, done, fail) ->
                ctx.presenters().updateRule().update(new UpdateClassificationRuleCommand(rule.id(), draft),
                        saved -> {
                            done.run();
                            ctx.changed().run();
                        },
                        error -> fail.accept(ctx.errors().describe(error))));
    }

    private void showRuleDialog(boolean editing, ClassificationRuleDraft draft, Submitter submitter) {
        ctx.ensureOpen().run();
        ruleDialog.show(ctx.window().get(), editing, draft, submitter, this::applyNow);
    }

    private void createSubmitter(ClassificationRuleDraft draft, Runnable done, Consumer<String> fail) {
        ctx.presenters().createRule().create(draft,
                saved -> {
                    done.run();
                    ctx.changed().run();
                },
                error -> fail.accept(ctx.errors().describe(error)));
    }

    private void deleteRule(RuleVm row) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, ctx.messages().get(
                "classification.rule.deleteConfirm", row.patternText()), ButtonType.OK, ButtonType.CANCEL);
        confirm.initOwner(ctx.window().get());
        confirm.setHeaderText(null);
        DialogFrame.undecorate(confirm);
        if (confirm.showAndWait().filter(button -> button == ButtonType.OK).isEmpty()) {
            return;
        }
        ctx.presenters().deleteRule().delete(row.id(), id -> ctx.changed().run(), error -> {
            ctx.onError().accept(error);
            reload();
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
        ctx.presenters().reorderRules().reorder(order, count -> {
            ctx.changed().run();
            rules.tableView().getSelectionModel().select(to);
        }, error -> {
            ctx.onError().accept(error);
            reload();
        });
    }

    private void applyNow() {
        ctx.presenters().applyRules().apply(result -> {
            ctx.toast().accept(ctx.messages().get("classification.applied", result.matched(), result.written(),
                    result.cleared()), Tone.SUCCESS);
            reloadUnclassified.run();
            ctx.dashboard().run();
        }, ctx.onError()::accept);
    }
}
