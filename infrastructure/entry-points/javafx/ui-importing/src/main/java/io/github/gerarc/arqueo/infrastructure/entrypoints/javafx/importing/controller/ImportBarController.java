package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller;

import javafx.scene.control.CheckBox;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.component.ImportActions;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.component.ImportProgress;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.component.ImportResultsTable;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.mapper.ImportResultMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.model.Observed;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.presenter.ImportStatementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportSummaryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.CollapsiblePanel;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * The import area at the bottom of the window: the import buttons, the progress, one row per file as it finishes
 * and the summary. It also gives the toolbar its import menu. Drops and picks both end in the presenter.
 */
public final class ImportBarController implements ImportStatementsPresenter.View {

    private final Messages messages;
    private final CodeMessages codes;
    private final ImportStatementsPresenter presenter;
    private final ImportActions actions;
    private final BooleanProperty busy = new SimpleBooleanProperty(false);

    private final DataTable<ImportRowVm> table;
    private final ImportProgress progress;
    private final VBox messageSlot = new VBox();
    private final CollapsiblePanel panel;

    private final List<ImportRowVm> observedRows = new ArrayList<>();
    private Integer observedTotal;
    private CompletableFuture<Observed> awaited;

    public ImportBarController(Messages messages, ImportStatementsPresenter presenter, Supplier<Window> owner) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.presenter = Objects.requireNonNull(presenter, "presenter");
        this.actions = new ImportActions(messages, presenter, owner);

        table = ImportResultsTable.create(messages, paths -> presenter.importPaths(List.of(paths)), busy);
        progress = new ImportProgress(messages);

        CheckBox readAgain = new CheckBox(messages.get("import.readAgain"));
        readAgain.disableProperty().bind(busy);
        readAgain.selectedProperty().addListener((observed, before, now) -> presenter.setReadAgain(now));

        HBox header = new HBox(S, readAgain, progress);
        header.getChildren().addAll(0, actions.buttons(busy));
        header.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(S, header, messageSlot, table);
        content.setPadding(new Insets(4, 12, 12, 12));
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
        return actions.toolbarMenu(busy);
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
        actions.chooseFiles();
    }

    /** Asks for a folder and imports the PDFs inside it. */
    public void chooseFolder() {
        actions.chooseFolder();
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
        table.setItems(List.of());
        messageSlot.getChildren().clear();
        progress.start(total);
        panel.setExpanded(true);
    }

    @Override
    public void fileFinished(ImportRowVm row) {
        observedRows.add(row);
        ImportResultsTable.append(table, row);
        progress.advance();
    }

    @Override
    public void importFinished(ImportSummaryVm summary) {
        busy.set(false);
        progress.stop();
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
        progress.stop();
        show(Tone.DANGER, messages.get("import.error", codes.describe(error.code(), error.params())));
        panel.setExpanded(true);
        if (awaited != null) {
            awaited.completeExceptionally(new IllegalStateException(error.code()));
            awaited = null;
        }
    }

    private void show(Tone tone, String text) {
        messageSlot.getChildren().setAll(new Banner(tone, text).dismissible(() -> messageSlot.getChildren().clear()));
    }
}
