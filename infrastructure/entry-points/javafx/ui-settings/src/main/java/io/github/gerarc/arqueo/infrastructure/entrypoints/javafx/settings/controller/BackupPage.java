package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.controller;

import io.github.gerarc.arqueo.domain.data.api.ExportBackupServicePort;
import io.github.gerarc.arqueo.domain.data.api.GetLastBackupServicePort;
import io.github.gerarc.arqueo.domain.data.api.RestoreBackupServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.uikit.component.organism.ConfirmDialog;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsUiModuleConstants.SPACING;

/** The Data tab of Settings: make a backup, or replace the data with one. */
final class BackupPage {

    private final UiContext ui;
    private final ExportBackupServicePort export;
    private final RestoreBackupServicePort restore;
    private final GetLastBackupServicePort last;

    BackupPage(UiContext ui, ExportBackupServicePort export, RestoreBackupServicePort restore,
            GetLastBackupServicePort last) {
        this.ui = ui;
        this.export = export;
        this.restore = restore;
        this.last = last;
    }

    Node content() {
        Label when = new Label();
        Button create = new Button(ui.messages().get("settings.backup.create"));
        Button replace = new Button(ui.messages().get("settings.backup.restore"));
        create.setOnAction(event -> create(when));
        replace.setOnAction(event -> restore());
        Label about = new Label(ui.messages().get("settings.backup.about"));
        about.setWrapText(true);
        showLast(when);
        return new VBox(SPACING, about, when, new HBox(SPACING, create, replace));
    }

    private void create(Label when) {
        FileChooser chooser = chooser();
        chooser.setInitialFileName("arqueo-backup-" + LocalDate.now() + ".db");
        File target = chooser.showSaveDialog(ui.host().owner());
        if (target == null) {
            return;
        }
        BackgroundCalls.run(ui.writer(), ui.ui(), () -> {
            export.exportBackup(target.toPath());
            return Boolean.TRUE;
        }, done -> {
            ui.host().toast(ui.messages().get("settings.backup.done"), Tone.SUCCESS);
            showLast(when);
        }, this::fail);
    }

    private void restore() {
        File source = chooser().showOpenDialog(ui.host().owner());
        if (source == null || !ConfirmDialog.ask(ui.host().owner(), ui.messages().get("settings.backup.confirm"),
                ui.messages().get("settings.backup.confirmAction"), true)) {
            return;
        }
        BackgroundCalls.run(ui.writer(), ui.ui(), () -> {
            restore.restoreBackup(source.toPath());
            return Boolean.TRUE;
        }, done -> Platform.exit(), this::fail);
    }

    private void showLast(Label when) {
        Supplier<String> read = () -> last.lastBackup()
                .map(instant -> ui.messages().get("settings.backup.last",
                        ui.formats().date(LocalDate.ofInstant(instant, ZoneId.systemDefault()))))
                .orElseGet(() -> ui.messages().get("settings.backup.never"));
        BackgroundCalls.run(ui.background(), ui.ui(), read, when::setText, this::fail);
    }

    private FileChooser chooser() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                ui.messages().get("settings.backup.fileType"), "*.db"));
        return chooser;
    }

    private void fail(Throwable error) {
        ErrorVm shown = ErrorMapper.toErrorVm(error);
        ui.host().toast(new CodeMessages(ui.messages()).describe(shown.code(), shown.params()), Tone.WARNING);
    }
}
