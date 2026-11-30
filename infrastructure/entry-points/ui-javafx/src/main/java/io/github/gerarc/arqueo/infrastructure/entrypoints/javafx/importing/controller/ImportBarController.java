package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.utils.constants.ImportBarControllerConstants.TABLE_HEIGHT;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.mapper.ImportResultMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.model.Observed;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.presenter.ImportStatementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportSummaryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.CollapsiblePanel;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.file.FilePickers;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * The import area at the bottom of the window: the import buttons, the progress, one row per file as it finishes
 * and the summary. It also gives the toolbar its import menu. Drops and picks both end in the presenter.
 */
public final class ImportBarController implements ImportStatementsPresenter.View {

    private final Messages messages;
    private final CodeMessages codes;
    private final ImportStatementsPresenter presenter;
    private final Supplier<Window> owner;
    private final BooleanProperty busy = new SimpleBooleanProperty(false);

    private final DataTable<ImportRowVm> table = new DataTable<>();
    private final ProgressBar progress = new ProgressBar(0);
    private final Label progressText = new Label();
    private final VBox messageSlot = new VBox();
    private final CollapsiblePanel panel;

    private final List<ImportRowVm> observedRows = new ArrayList<>();
    private Integer observedTotal;
    private int done;
    private int expected;
    private CompletableFuture<Observed> awaited;

    public ImportBarController(Messages messages, ImportStatementsPresenter presenter, Supplier<Window> owner) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.presenter = Objects.requireNonNull(presenter, "presenter");
        this.owner = owner;

        table.column(messages.get("import.column.position"), row -> String.valueOf(row.position()),
                ColumnOption.UNSORTABLE, ColumnOption.RIGHT)
                .column(messages.get("import.column.file"), ImportRowVm::fileName)
                .nodeColumn(messages.get("import.column.status"), row -> new Badge(row.statusText(), row.tone()),
                        null)
                .column(messages.get("import.column.detail"), ImportRowVm::detailText)
                .placeholder(messages.get("import.results.empty"), null);
        table.setPrefHeight(TABLE_HEIGHT);
        table.setMinHeight(TABLE_HEIGHT);

        progress.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(progress, Priority.ALWAYS);
        progress.setVisible(false);
        progressText.getStyleClass().add("uk-muted");

        Button files = new Button(messages.get("import.button.files"));
        files.setOnAction(event -> chooseFiles());
        files.disableProperty().bind(busy);
        Button folder = new Button(messages.get("import.button.folder"));
        folder.setOnAction(event -> chooseFolder());
        folder.disableProperty().bind(busy);
        HBox header = new HBox(8, files, folder, progress, progressText);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(8, header, messageSlot, table);
        content.setPadding(new Insets(4, 0, 0, 0));
        VBox.setVgrow(table, Priority.ALWAYS);
        panel = new CollapsiblePanel(messages.get("import.results.title"), content);
        panel.getStyleClass().add("uk-bottom-panel");
    }

    /** Connects to the presenter and shows this session's earlier rows again. */
    public void start(ImportResultMapper mapper, Runnable onFinished) {
        presenter.attach(this, mapper, onFinished);
    }

    public Region root() {
        return panel;
    }

    /** A menu for the toolbar with the same two actions; it is disabled while an import runs. */
    public Node toolbarMenu() {
        MenuItem files = new MenuItem(messages.get("import.button.files"));
        files.setOnAction(event -> chooseFiles());
        MenuItem folder = new MenuItem(messages.get("import.button.folder"));
        folder.setOnAction(event -> chooseFolder());
        MenuButton menu = new MenuButton(messages.get("import.toolbar.menu"), null, files, folder);
        menu.disableProperty().bind(busy);
        return menu;
    }

    /** Files or folders dropped on the window. */
    public void dropped(List<Path> paths) {
        presenter.importPaths(paths);
    }

    /** Imports the given paths and completes with what this view showed (exceptionally on an error). */
    public CompletableFuture<Observed> importAndObserve(List<Path> paths) {
        CompletableFuture<Observed> own = new CompletableFuture<>();
        awaited = own;
        presenter.importPaths(paths);
        return own;
    }

    /** Asks for PDF files and imports them. */
    public void chooseFiles() {
        List<Path> chosen = FilePickers.openFiles(owner.get(), messages.get("import.dialog.files.title"),
                messages.get("import.dialog.files.filter"), "pdf");
        presenter.importPaths(chosen);
    }

    /** Asks for a folder and imports the PDFs inside it. */
    public void chooseFolder() {
        FilePickers.chooseDirectory(owner.get(), messages.get("import.dialog.folder.title"))
                .ifPresent(folder -> presenter.importPaths(List.of(folder)));
    }

    // ------------------------------------------------------------------------------------ view

    @Override
    public void showBusy() {
        show(Tone.WARNING, messages.get("import.busy"));
        panel.setExpanded(true);
    }

    @Override
    public void importStarted(int total) {
        busy.set(true);
        observedRows.clear();
        observedTotal = total;
        done = 0;
        expected = total;
        table.setItems(List.of());
        messageSlot.getChildren().clear();
        progress.setVisible(true);
        progress.setProgress(total == 0 ? 1 : 0);
        progressText.setText(messages.get("import.progress", "0", String.valueOf(total)));
        panel.setExpanded(true);
    }

    @Override
    public void fileFinished(ImportRowVm row) {
        done++;
        observedRows.add(row);
        table.itemsProperty().get().add(row);
        table.tableView().scrollTo(row);
        progress.setProgress(expected == 0 ? 1 : (double) done / expected);
        progressText.setText(messages.get("import.progress", String.valueOf(done), String.valueOf(expected)));
    }

    @Override
    public void importFinished(ImportSummaryVm summary) {
        busy.set(false);
        progress.setVisible(false);
        progressText.setText("");
        show(summary.tone(), summary.text());
        panel.setExpanded(true);
        if (awaited != null) {
            awaited.complete(new Observed(observedTotal, List.copyOf(observedRows), summary));
            awaited = null;
        }
    }

    @Override
    public void showError(ErrorVm error) {
        busy.set(false);
        progress.setVisible(false);
        progressText.setText("");
        show(Tone.DANGER, messages.get("import.error", codes.describe(error.code(), error.params())));
        panel.setExpanded(true);
        if (awaited != null) {
            awaited.completeExceptionally(new IllegalStateException(error.code()));
            awaited = null;
        }
    }

    private void show(Tone tone, String text) {
        messageSlot.getChildren().setAll(new Banner(tone, text));
    }
}
