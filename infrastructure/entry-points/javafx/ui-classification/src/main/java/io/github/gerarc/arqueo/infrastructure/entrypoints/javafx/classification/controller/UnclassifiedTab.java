package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.model.ClassifyMovementCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.ClassificationTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.UnclassifiedFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.UnclassifiedMatcher;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.UnclassifiedGroup;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.UnclassifiedGroups;
import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import javafx.scene.control.ScrollPane;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.scene.control.CheckBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationControllerConstants.TABLE_MIN_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.RuleDialogConstants.MAX_PATTERN;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * The unclassified tab: movements with no type or category, filtered as a rule would filter them (and by account and
 * date besides), to classify by hand, all the filtered ones at once, or to turn the filter into a rule.
 */
final class UnclassifiedTab {

    private final ClassificationTabContext ctx;
    private final ClassifyDialog classifyDialog;
    private final Consumer<UnclassifiedVm> createRule;
    private final Consumer<ClassificationRuleDraft> createRuleFromFilter;
    private final UnclassifiedFilterBar filters;
    private final DataTable<UnclassifiedVm> unclassified = new DataTable<>();
    private final DataTable<UnclassifiedGroup> groups = new DataTable<>();
    private final CheckBox grouped = new CheckBox();
    private final Label count = new Label();
    private final Button classifyFiltered = new Button();
    private List<UnclassifiedVm> all = List.of();
    private List<UnclassifiedVm> shown = List.of();

    UnclassifiedTab(ClassificationTabContext ctx, ClassifyDialog classifyDialog, EnumLabels labels,
            Consumer<UnclassifiedVm> createRule, Consumer<ClassificationRuleDraft> createRuleFromFilter) {
        this.ctx = ctx;
        this.classifyDialog = classifyDialog;
        this.createRule = createRule;
        this.createRuleFromFilter = createRuleFromFilter;
        this.filters = new UnclassifiedFilterBar(ctx.messages(), labels, ctx.mapper());
        var m = ctx.messages();
        unclassified.column(m.get("classification.column.date"), UnclassifiedVm::dateText, ColumnOption.SINGLE_LINE)
                .column(m.get("classification.column.account"), UnclassifiedVm::accountLabel,
                        ColumnOption.PHONE_HIDDEN)
                .column(m.get("classification.column.description"), UnclassifiedVm::description)
                .nodeColumn(m.get("classification.column.amount"),
                        row -> new AmountLabel(row.amount(), ignored -> row.amountText()),
                        Comparator.comparing(UnclassifiedVm::amount), UnclassifiedVm::amountText,
                        ColumnOption.RIGHT, ColumnOption.MONO, ColumnOption.SINGLE_LINE)
                .placeholder(m.get("classification.unclassified.empty"), m.get("classification.unclassified.hint"));
        groups.column(m.get("classification.column.description"), UnclassifiedGroup::description, ColumnOption.PRIMARY)
                .formattedColumn(m.get("classification.column.times"), group -> group.rows().size(), String::valueOf,
                        ColumnOption.RIGHT)
                .column(m.get("classification.column.latest"), group -> group.rows().getFirst().dateText(),
                        ColumnOption.SINGLE_LINE)
                .placeholder(m.get("classification.unclassified.empty"), m.get("classification.unclassified.hint"));
        grouped.setText(m.get("classification.unclassified.grouped"));
        grouped.setSelected(true);
        grouped.selectedProperty().addListener((observable, previous, current) -> showGrouping());
        filters.filterProperty().addListener((observable, previous, current) -> applyFilter());
    }

    Node node() {
        var m = ctx.messages();
        Button classify = new Button(m.get("classification.button.classify"));
        classify.setOnAction(event -> classifySelected());
        Button rule = new Button(m.get("classification.button.createRule"));
        rule.setOnAction(event -> first().ifPresent(createRule));
        classifyFiltered.setOnAction(event -> classifyAllShown());
        Button ruleFromFilters = new Button(m.get("classification.button.ruleFromFilters"));
        ruleFromFilters.setOnAction(event -> ruleFromFilters());
        ruleFromFilters.disableProperty().bind(filters.filterProperty().map(UnclassifiedFilter::isNone));
        Button refresh = new Button(m.get("classification.button.refresh"));
        refresh.setOnAction(event -> reload());
        BooleanBinding nothing = Bindings.createBooleanBinding(() -> first().isEmpty(),
                unclassified.selectedProperty(), groups.selectedProperty(), grouped.selectedProperty());
        classify.disableProperty().bind(nothing);
        rule.disableProperty().bind(nothing);
        count.getStyleClass().add("uk-muted");
        FlowPane actions = new FlowPane(S, S, grouped, classify, rule, classifyFiltered, ruleFromFilters, refresh, count);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(S, filters.node(), actions, unclassified, groups);
        VBox.setVgrow(groups, Priority.ALWAYS);
        showGrouping();
        box.setPadding(new Insets(S, 0, 0, 0));
        VBox.setVgrow(unclassified, Priority.ALWAYS);
        actions.prefWrapLengthProperty().bind(box.widthProperty());
        applyFilter();
        // In a short window the filters take most of the height: the tab scrolls instead of squeezing the tables out.
        unclassified.setMinHeight(TABLE_MIN_HEIGHT);
        groups.setMinHeight(TABLE_MIN_HEIGHT);
        ScrollPane scroll = new ScrollPane(box);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        return scroll;
    }

    void reload() {
        ctx.presenters().listUnclassified().list(list -> {
            all = ctx.mapper().unclassified(list);
            filters.setOptions(all);
            applyFilter();
        }, ctx.onError()::accept);
    }

    private void applyFilter() {
        UnclassifiedFilter filter = filters.filterProperty().get();
        shown = UnclassifiedMatcher.apply(filter, all);
        unclassified.setItems(shown);
        groups.setItems(UnclassifiedGroups.of(shown));
        var m = ctx.messages();
        count.setText(filter.isNone() ? m.get("classification.unclassified.count", all.size())
                : m.get("classification.filter.count", shown.size(), all.size()));
        classifyFiltered.setText(m.get("classification.button.classifyFiltered", shown.size()));
        classifyFiltered.setDisable(shown.isEmpty());
    }

    /** Narrows the list to one description. */
    void show(String description) {
        filters.show(description);
    }

    private void showGrouping() {
        Nodes.show(groups, grouped.isSelected());
        Nodes.show(unclassified, !grouped.isSelected());
    }

    /** The selected movement, or the newest one of the selected group. */
    private Optional<UnclassifiedVm> first() {
        if (grouped.isSelected()) {
            return Optional.ofNullable(groups.selectedProperty().get()).map(group -> group.rows().getFirst());
        }
        return Optional.ofNullable(unclassified.selectedProperty().get());
    }

    private void classifySelected() {
        UnclassifiedGroup group = groups.selectedProperty().get();
        if (grouped.isSelected() && group != null && group.rows().size() > 1) {
            classifyAll(group.rows());
        } else {
            first().ifPresent(this::classify);
        }
    }

    private void classify(UnclassifiedVm row) {
        classifyDialog.show(ctx.window().get(), row).ifPresent(command ->
                ctx.presenters().classifyMovement().classify(command, id -> ctx.changed().run(),
                        ctx.onError()::accept));
    }

    /** One type and category for every filtered movement, written one after the other and refreshed once at the end. */
    private void classifyAllShown() {
        classifyAll(shown);
    }

    private void classifyAll(List<UnclassifiedVm> rows) {
        List<UnclassifiedVm> targets = List.copyOf(rows);
        classifyDialog.showMany(ctx.window().get(), targets.size()).ifPresent(choice ->
                classifyFrom(targets, 0, choice));
    }

    private void classifyFrom(List<UnclassifiedVm> targets, int index, ClassifyMovementCommand choice) {
        if (index >= targets.size()) {
            ctx.changed().run();
            ctx.toast().accept(ctx.messages().get("classification.filter.classified", targets.size()), Tone.SUCCESS);
            return;
        }
        ClassifyMovementCommand command = new ClassifyMovementCommand(targets.get(index).movementId(), choice.type(),
                choice.categoryId());
        ctx.presenters().classifyMovement().classify(command, id -> classifyFrom(targets, index + 1, choice), error -> {
            ctx.onError().accept(error);
            ctx.changed().run();
        });
    }

    /** The rule dialog, filled with what a rule can express of the filter; the rest is said in a toast. */
    private void ruleFromFilters() {
        UnclassifiedFilter f = filters.filterProperty().get();
        String pattern = f.text().length() > MAX_PATTERN ? f.text().substring(0, MAX_PATTERN) : f.text();
        if (!f.ruleCanExpress()) {
            ctx.toast().accept(ctx.messages().get("classification.filter.ruleNote"), Tone.WARNING);
        }
        createRuleFromFilter.accept(new ClassificationRuleDraft(f.mode(), pattern, f.kind(), f.institution(), f.sign(),
                Optional.empty(), Optional.empty(), true, f.min(), f.max(), f.day(), f.lastDay()));
    }
}
