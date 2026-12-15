package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportRowVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import javafx.beans.value.ObservableBooleanValue;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;

import java.nio.file.Path;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.utils.constants.ImportBarControllerConstants.TABLE_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.utils.constants.ImportBarControllerConstants.TABLE_MIN_HEIGHT;

/** The table with one row per imported file, filled as each file finishes. */
public final class ImportResultsTable {

    private ImportResultsTable() {
    }

    public static DataTable<ImportRowVm> create(Messages messages, Consumer<Path> retry, ObservableBooleanValue busy) {
        DataTable<ImportRowVm> table = new DataTable<>();
        table.column(messages.get("import.column.position"), row -> String.valueOf(row.position()),
                ColumnOption.UNSORTABLE, ColumnOption.RIGHT)
                .column(messages.get("import.column.file"), ImportRowVm::fileName)
                .nodeColumn(messages.get("import.column.status"), row -> new Badge(row.statusText(), row.tone()),
                        null)
                .column(messages.get("import.column.detail"), ImportRowVm::detailText)
                .nodeColumn(messages.get("import.column.actions"), row -> retryButton(messages, row, retry, busy),
                        null, ColumnOption.UNSORTABLE)
                .placeholder(messages.get("import.results.empty"), null);
        table.setPrefHeight(TABLE_HEIGHT);
        table.setMinHeight(TABLE_MIN_HEIGHT);
        return table;
    }

    /** A Retry button for a failed file, nothing for the others; disabled while an import runs. */
    private static Node retryButton(Messages messages, ImportRowVm row, Consumer<Path> retry,
            ObservableBooleanValue busy) {
        if (!row.failed()) {
            return new Region();
        }
        Button button = new Button(messages.get("import.retry"));
        button.setOnAction(event -> retry.accept(row.source()));
        button.disableProperty().bind(busy);
        return button;
    }

    /** Adds a row at the end and scrolls to it. */
    public static void append(DataTable<ImportRowVm> table, ImportRowVm row) {
        table.itemsProperty().get().add(row);
        table.tableView().scrollTo(row);
    }
}
