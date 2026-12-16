package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.controller;

import io.github.gerarc.arqueo.domain.data.model.PendingWrite;
import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.mapper.PluginsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.PluginPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.viewmodel.PluginVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.List;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsConstants.BULK_MAX;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsConstants.BULK_MIN;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsConstants.GAP;

/**
 * The plugins card of the Settings view: the folder the plugins are read from, one row per plugin file with its
 * status, and the buttons to approve or revoke it. Nothing external runs until the user approves that exact file, and
 * a change applies the next time the application starts.
 */
public final class PluginsController {

    private final Messages messages;
    private final CodeMessages codes;
    private final PluginsMapper mapper;
    private final PluginPresenters presenters;
    private final Supplier<Window> owner;
    private final VBox rows = new VBox(GAP);
    private final VBox pendingBox = new VBox(GAP);
    private final PluginSettingsSections sections = new PluginSettingsSections();
    private final VBox root;

    public PluginsController(Messages messages, PluginPresenters presenters, Supplier<Window> owner) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = new PluginsMapper(messages);
        this.presenters = presenters;
        this.owner = owner;
        root = new VBox(GAP, wrapped(messages.get("settings.plugins.note")));
        if (presenters.directory().isEmpty()) {
            root.getChildren().add(wrapped(messages.get("settings.plugins.off")));
            return;
        }
        TextField folder = new TextField(presenters.directory().get().toString());
        folder.setEditable(false);
        Button refresh = new Button(messages.get("settings.plugins.refresh"));
        refresh.setOnAction(event -> presenters.rescan().rescan(this::show, this::showError));
        HBox folderRow = new HBox(GAP, new Label(messages.get("settings.plugins.folder")), folder, refresh);
        folderRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(folder, Priority.ALWAYS);
        Spinner<Integer> threshold = new Spinner<>(BULK_MIN, BULK_MAX, presenters.bulkThreshold().getAsInt());
        threshold.setEditable(true);
        threshold.valueProperty().addListener((observable, before, now) -> presenters.saveBulkThreshold().accept(now));
        Label thresholdLabel = new Label(messages.get("settings.plugins.bulk.label"));
        thresholdLabel.setWrapText(true);
        HBox thresholdRow = new HBox(GAP, thresholdLabel, threshold);
        thresholdRow.setAlignment(Pos.CENTER_LEFT);
        root.getChildren().addAll(folderRow, thresholdRow, pendingBox, rows, sections.root());
        presenters.onPendingChange().accept(() -> javafx.application.Platform.runLater(this::refreshPending));
        refresh();
        refreshPending();
    }

    /** The batches of writes plugins asked for that wait for the user's answer. */
    private void refreshPending() {
        presenters.pending().load(waiting -> {
            pendingBox.getChildren().clear();
            if (waiting.isEmpty()) {
                return;
            }
            pendingBox.getChildren().add(new Label(messages.get("settings.plugins.pending.title")));
            for (PendingWrite write : waiting) {
                Button apply = new Button(messages.get("settings.plugins.pending.apply"));
                apply.setOnAction(event -> presenters.pending().answer(write.id(), true, this::refreshPending,
                        this::showError));
                Button reject = new Button(messages.get("settings.plugins.pending.reject"));
                reject.setOnAction(event -> presenters.pending().answer(write.id(), false, this::refreshPending,
                        this::showError));
                Label what = wrapped(messages.get("settings.plugins.pending.item", write.actor(), write.size()));
                HBox.setHgrow(what, Priority.ALWAYS);
                HBox line = new HBox(GAP, what, apply, reject);
                line.setAlignment(Pos.CENTER_LEFT);
                pendingBox.getChildren().add(line);
            }
        }, this::showError);
    }

    public Node root() {
        return root;
    }

    private void refresh() {
        presenters.list().load(this::show, this::showError);
    }

    private void show(List<PluginInfo> plugins) {
        sections.show(presenters.settingsSections().get());
        rows.getChildren().clear();
        if (plugins.isEmpty()) {
            rows.getChildren().add(wrapped(messages.get("settings.plugins.empty")));
            return;
        }
        mapper.map(plugins).forEach(plugin -> rows.getChildren().add(row(plugin)));
    }

    private void showError(ErrorVm error) {
        rows.getChildren().setAll(wrapped(messages.get("settings.plugins.error",
                codes.describe(error.code(), error.params()))));
    }

    private Node row(PluginVm plugin) {
        Label name = new Label(plugin.title());
        Badge status = new Badge(messages.get(statusKey(plugin.status())), tone(plugin.status()));
        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(GAP, name, status, spacer);
        top.setAlignment(Pos.CENTER_LEFT);
        if (plugin.canApprove()) {
            Button approve = new Button(messages.get("settings.plugins.approve"));
            approve.setOnAction(event -> confirmApprove(plugin));
            top.getChildren().add(approve);
        }
        if (plugin.approved() && plugin.status() != PluginStatus.LOADED) {
            // Cut off for failing or for taking too long (or stopped): approved, so it can start again.
            Button start = new Button(messages.get("settings.plugins.start"));
            start.setOnAction(event -> presenters.approval().set(plugin.sha256(), true, this::refresh,
                    this::showError));
            top.getChildren().add(start);
        }
        if (plugin.approved()) {
            Button changes = new Button(messages.get("settings.plugins.changes"));
            changes.setOnAction(event -> showChanges(plugin));
            top.getChildren().add(changes);
            Button undo = new Button(messages.get("settings.plugins.undo"));
            undo.setOnAction(event -> confirmUndo(plugin));
            top.getChildren().add(undo);
            Button revoke = new Button(messages.get("settings.plugins.revoke"));
            revoke.setOnAction(event -> presenters.approval().set(plugin.sha256(), false, this::refresh,
                    this::showError));
            top.getChildren().add(revoke);
        }
        VBox box = new VBox(4, top, wrapped(messages.get("settings.plugins.file", plugin.fileName(), plugin.shortHash())));
        if (!plugin.contributions().isEmpty()) {
            box.getChildren().add(wrapped(messages.get("settings.plugins.contributions", plugin.contributions())));
        }
        box.getChildren().add(wrapped(messages.get("settings.plugins.permissions",
                plugin.permissions().isEmpty() ? messages.get("settings.plugins.permissions.none") : plugin.permissions())));
        if (!plugin.reasonText().isEmpty()) {
            box.getChildren().add(wrapped(plugin.reasonText()));
        }
        return box;
    }

    /** What the plugin changed, newest first, with whether each change was undone. */
    private void showChanges(PluginVm plugin) {
        presenters.changes().load(plugin.fileName(), changes -> {
            String text = changes.isEmpty() ? messages.get("settings.plugins.changes.empty")
                    : changes.stream().map(change -> messages.get("settings.plugins.changes.line",
                            java.time.LocalDateTime.ofInstant(change.at(), java.time.ZoneId.systemDefault())
                                    .truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString().replace('T', ' '),
                            messages.get(operationKey(change.operation())),
                            change.entity(),
                            change.undone() ? messages.get("settings.plugins.changes.undone") : ""))
                            .collect(java.util.stream.Collectors.joining("\n"));
            TextArea area = new TextArea(text);
            area.setEditable(false);
            area.setPrefRowCount(14);
            area.setPrefColumnCount(60);
            Alert dialog = new Alert(Alert.AlertType.INFORMATION, "", ButtonType.OK);
            dialog.initOwner(owner.get());
            dialog.setTitle(messages.get("settings.plugins.changes.title", plugin.title()));
            dialog.setHeaderText(null);
            dialog.getDialogPane().setContent(area);
            DialogFrame.undecorate(dialog);
            dialog.showAndWait();
        }, this::showError);
    }

    private static String operationKey(io.github.gerarc.arqueo.domain.data.model.ChangeOperation operation) {
        return switch (operation) {
            case CREATE -> "settings.plugins.changes.op.create";
            case UPDATE -> "settings.plugins.changes.op.update";
            case DELETE -> "settings.plugins.changes.op.delete";
            case BATCH -> "settings.plugins.changes.op.batch";
        };
    }

    private void confirmUndo(PluginVm plugin) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                messages.get("settings.plugins.undo.confirm", plugin.title()), ButtonType.OK, ButtonType.CANCEL);
        confirm.initOwner(owner.get());
        confirm.setHeaderText(null);
        DialogFrame.undecorate(confirm);
        if (confirm.showAndWait().filter(button -> button == ButtonType.OK).isEmpty()) {
            return;
        }
        presenters.undo().undo(plugin.fileName(), result -> {
            Alert done = new Alert(Alert.AlertType.INFORMATION, messages.get("settings.plugins.undo.done",
                    result.undone(), result.conflicts().size()), ButtonType.OK);
            done.initOwner(owner.get());
            done.setHeaderText(null);
            DialogFrame.undecorate(done);
            done.showAndWait();
        }, this::showError);
    }

    private void confirmApprove(PluginVm plugin) {
        String permissions = plugin.permissions().isEmpty()
                ? messages.get("settings.plugins.permissions.none") : plugin.permissions();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                messages.get("settings.plugins.confirm", plugin.title(), plugin.shortHash(), permissions),
                ButtonType.OK, ButtonType.CANCEL);
        confirm.initOwner(owner.get());
        confirm.setHeaderText(null);
        DialogFrame.undecorate(confirm);
        if (confirm.showAndWait().filter(button -> button == ButtonType.OK).isEmpty()) {
            return;
        }
        presenters.approval().set(plugin.sha256(), true, this::refresh, this::showError);
    }

    private static String statusKey(PluginStatus status) {
        return switch (status) {
            case LOADED -> "settings.plugins.status.loaded";
            case PENDING_APPROVAL -> "settings.plugins.status.pending";
            case INCOMPATIBLE_API -> "settings.plugins.status.incompatible";
            case CONFLICT -> "settings.plugins.status.conflict";
            case FAILED -> "settings.plugins.status.failed";
        };
    }

    private static Tone tone(PluginStatus status) {
        return switch (status) {
            case LOADED -> Tone.SUCCESS;
            case PENDING_APPROVAL -> Tone.WARNING;
            case INCOMPATIBLE_API, CONFLICT, FAILED -> Tone.DANGER;
        };
    }

    private static Label wrapped(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("uk-muted");
        return label;
    }
}
