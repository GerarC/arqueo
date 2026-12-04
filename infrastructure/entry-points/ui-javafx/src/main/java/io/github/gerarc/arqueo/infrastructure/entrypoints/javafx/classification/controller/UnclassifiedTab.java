package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.ClassificationTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The unclassified tab: movements with no type or category, to classify by hand or to turn into a rule. */
final class UnclassifiedTab {

    private final ClassificationTabContext ctx;
    private final ClassifyDialog classifyDialog;
    private final Consumer<UnclassifiedVm> createRule;
    private final DataTable<UnclassifiedVm> unclassified = new DataTable<>();
    private final Label count = new Label();

    UnclassifiedTab(ClassificationTabContext ctx, ClassifyDialog classifyDialog,
            Consumer<UnclassifiedVm> createRule) {
        this.ctx = ctx;
        this.classifyDialog = classifyDialog;
        this.createRule = createRule;
        var m = ctx.messages();
        unclassified.column(m.get("classification.column.date"), UnclassifiedVm::dateText)
                .column(m.get("classification.column.account"), UnclassifiedVm::accountLabel)
                .column(m.get("classification.column.description"), UnclassifiedVm::description)
                .nodeColumn(m.get("classification.column.amount"),
                        row -> new AmountLabel(row.amount(), ignored -> row.amountText()),
                        Comparator.comparing(UnclassifiedVm::amount), ColumnOption.RIGHT)
                .placeholder(m.get("classification.unclassified.empty"), m.get("classification.unclassified.hint"));
    }

    Node node() {
        var m = ctx.messages();
        Button classify = new Button(m.get("classification.button.classify"));
        classify.setOnAction(event -> selected().ifPresent(this::classify));
        Button rule = new Button(m.get("classification.button.createRule"));
        rule.setOnAction(event -> selected().ifPresent(createRule));
        Button refresh = new Button(m.get("classification.button.refresh"));
        refresh.setOnAction(event -> reload());
        classify.disableProperty().bind(unclassified.selectedProperty().isNull());
        rule.disableProperty().bind(unclassified.selectedProperty().isNull());
        count.getStyleClass().add("uk-muted");
        HBox actions = new HBox(S, classify, rule, refresh, count);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(S, actions, unclassified);
        box.setPadding(new Insets(S, 0, 0, 0));
        VBox.setVgrow(unclassified, Priority.ALWAYS);
        return box;
    }

    void reload() {
        ctx.presenters().listUnclassified().list(list -> {
            unclassified.setItems(ctx.mapper().unclassified(list));
            count.setText(ctx.messages().get("classification.unclassified.count", list.size()));
        }, ctx.onError()::accept);
    }

    private Optional<UnclassifiedVm> selected() {
        return Optional.ofNullable(unclassified.selectedProperty().get());
    }

    private void classify(UnclassifiedVm row) {
        classifyDialog.show(ctx.window().get(), row).ifPresent(command ->
                ctx.presenters().classifyMovement().classify(command, id -> ctx.changed().run(),
                        ctx.onError()::accept));
    }
}
