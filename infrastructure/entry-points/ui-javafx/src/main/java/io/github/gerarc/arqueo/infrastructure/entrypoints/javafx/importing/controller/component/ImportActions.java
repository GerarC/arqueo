package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.presenter.ImportStatementsPresenter;
import io.github.gerarc.arqueo.uikit.util.file.FilePickers;
import javafx.beans.value.ObservableBooleanValue;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.stage.Window;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;

/** The two ways to start an import (pick files, pick a folder) and the controls that offer them. */
public final class ImportActions {

    private final Messages messages;
    private final ImportStatementsPresenter presenter;
    private final Supplier<Window> owner;

    public ImportActions(Messages messages, ImportStatementsPresenter presenter, Supplier<Window> owner) {
        this.messages = messages;
        this.presenter = presenter;
        this.owner = owner;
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

    /** The two buttons of the bar, disabled while an import runs. */
    public List<Button> buttons(ObservableBooleanValue busy) {
        Button files = new Button(messages.get("import.button.files"));
        files.setOnAction(event -> chooseFiles());
        Button folder = new Button(messages.get("import.button.folder"));
        folder.setOnAction(event -> chooseFolder());
        files.disableProperty().bind(busy);
        folder.disableProperty().bind(busy);
        return List.of(files, folder);
    }

    /** A menu for the toolbar with the same two actions, disabled while an import runs. */
    public Node toolbarMenu(ObservableBooleanValue busy) {
        MenuItem files = new MenuItem(messages.get("import.button.files"));
        files.setOnAction(event -> chooseFiles());
        MenuItem folder = new MenuItem(messages.get("import.button.folder"));
        folder.setOnAction(event -> chooseFolder());
        MenuButton menu = new MenuButton(messages.get("import.toolbar.menu"), null, files, folder);
        menu.disableProperty().bind(busy);
        return menu;
    }
}
