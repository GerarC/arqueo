package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller;

import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.component.EntryForm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model.TaxTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.TaxEntryVm;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Optional;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** A form on the left, the entries on the right; a double click on an entry edits it. */
final class TaxEntriesTab {

    private final TaxTabContext ctx;
    private final Node certificates;
    private final DataTable<TaxEntryVm> entries = new DataTable<>();
    private final EntryForm form;

    TaxEntriesTab(TaxTabContext ctx, Node certificates) {
        this.ctx = ctx;
        this.certificates = certificates;
        this.form = new EntryForm(ctx);
    }

    void show(TaxReport loaded) {
        entries.setItems(ctx.mapper().entries(loaded.entries()));
    }

    /** Clears the form and leaves edit mode (the window calls it when the year changes). */
    void leaveEdit() {
        form.leaveEdit();
    }

    Node node() {
        var m = ctx.messages();
        entries.column(m.get("tax.entries.block"), TaxEntryVm::blockText)
                .column(m.get("tax.entries.concept"), row -> row.entry().concept())
                .column(m.get("tax.entries.amount"), TaxEntryVm::amountText, ColumnOption.RIGHT, ColumnOption.MONO)
                .column(m.get("tax.entries.reference"), row -> row.entry().reference())
                .placeholder(m.get("tax.entries.empty"), m.get("tax.entries.hint"));
        entries.tableView().setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                selected().ifPresent(form::edit);
            }
        });
        Label help = new Label(m.get("tax.entries.help"));
        help.setWrapText(true);
        help.getStyleClass().add("uk-muted");
        VBox list = new VBox(S, help, entries, rowActions());
        VBox.setVgrow(entries, Priority.ALWAYS);
        HBox.setHgrow(list, Priority.ALWAYS);
        HBox box = new HBox(M, form.node(certificates), list);
        box.setPadding(new Insets(M, 0, 0, 0));
        return box;
    }

    private Node rowActions() {
        Button edit = new Button(ctx.messages().get("tax.entries.edit"));
        Button delete = new Button(ctx.messages().get("tax.entries.delete"));
        edit.disableProperty().bind(entries.selectedProperty().isNull());
        delete.disableProperty().bind(entries.selectedProperty().isNull());
        edit.setOnAction(_ -> selected().ifPresent(form::edit));
        delete.setOnAction(_ -> selected().ifPresent(row -> {
            if (row.entry().id().equals(form.editingId())) {
                form.leaveEdit();
            }
            ctx.presenter().removeEntry(row.entry().id(), ctx.reload(), ctx.onError());
        }));
        return new HBox(S, edit, delete);
    }

    private Optional<TaxEntryVm> selected() {
        return Optional.ofNullable(entries.selectedProperty().get());
    }
}
