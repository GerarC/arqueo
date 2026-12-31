package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.controller;

import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.keybinding.exception.InvalidKeybindingException;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingEntry;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.mapper.KeybindingMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter.KeybindingPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.ShortcutKeys;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.viewmodel.KeybindingVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.KEY_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.LABEL_WIDTH;

/**
 * The shortcuts card of the Settings view: one row per action with a button that shows its shortcut. Press the button,
 * then the new keys (Esc cancels, Delete or Backspace removes the shortcut). A shortcut another action uses is refused
 * and says which. Changes apply at once.
 */
public final class KeybindingsController {

    private final Messages messages;
    private final CodeMessages codes;
    private final KeybindingMapper mapper;
    private final KeybindingPresenters presenters;
    private final Runnable onChanged;
    private final VBox rows = new VBox(4);
    private final Label problem = new Label();
    private final VBox root;
    private List<KeybindingEntry> entries = List.of();
    private Button capturing;
    private String textBefore = "";
    private EventHandler<KeyEvent> captureFilter;
    private final ChangeListener<Boolean> focusLoss = (observable, was, focused) -> {
        if (!focused) {
            stopCapture();
        }
    };

    /** @param onChanged runs after a change was saved, so the window installs the new shortcuts */
    public KeybindingsController(Messages messages, KeybindingPresenters presenters, Runnable onChanged) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = new KeybindingMapper(messages);
        this.presenters = presenters;
        this.onChanged = onChanged;
        Label note = new MutedLabel(messages.get("settings.keybindings.note"), true);
        problem.setWrapText(true);
        Nodes.show(problem, false);
        problem.setStyle("-fx-text-fill: -color-danger-fg;");
        Button resetAll = new Button(messages.get("settings.keybindings.resetAll"));
        resetAll.setOnAction(event -> presenters.changes().reset(Optional.empty(), this::changed, this::fail));
        root = new VBox(GAP, note, rows, problem, resetAll);
        refresh();
    }

    public Node root() {
        return root;
    }

    private void refresh() {
        stopCapture();
        presenters.list().load(loaded -> {
            entries = loaded;
            show();
        }, this::fail);
    }

    private void show() {
        rows.getChildren().clear();
        List<KeybindingVm> vms = mapper.map(entries);
        for (int index = 0; index < vms.size(); index++) {
            rows.getChildren().add(row(vms.get(index), entries.get(index)));
        }
    }

    private Node row(KeybindingVm vm, KeybindingEntry entry) {
        Label name = new Label(vm.label());
        // The name gives way (and wraps) on a narrow window; the key and its button stay whole.
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setPrefWidth(LABEL_WIDTH);
        String none = messages.get("settings.keybindings.none");
        Button key = new Button(vm.shortcut().isEmpty() ? none : vm.shortcut());
        key.setPrefWidth(KEY_WIDTH);
        key.setMinWidth(Region.USE_PREF_SIZE);
        key.setOnAction(event -> capture(key, vm));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(GAP, name, key, spacer);
        row.setAlignment(Pos.CENTER_LEFT);
        if (vm.customized()) {
            Button reset = new Button(messages.get("settings.keybindings.reset"));
            reset.setMinWidth(Region.USE_PREF_SIZE);
            reset.setOnAction(event -> presenters.changes().reset(Optional.of(vm.actionId()), this::changed, this::fail));
            row.getChildren().add(reset);
        }
        return row;
    }

    /** Waits for the next key press on the button: it becomes the shortcut, unless it is Esc (cancel) or Delete. */
    private void capture(Button key, KeybindingVm vm) {
        stopCapture();
        capturing = key;
        textBefore = key.getText();
        key.setText(messages.get("settings.keybindings.press"));
        captureFilter = event -> {
            event.consume();
            onKey(event, vm);
        };
        key.addEventFilter(KeyEvent.KEY_PRESSED, captureFilter);
        key.focusedProperty().addListener(focusLoss);
        key.requestFocus();
    }

    private void onKey(KeyEvent event, KeybindingVm vm) {
        KeyCode code = event.getCode();
        if (code == KeyCode.ESCAPE) {
            stopCapture();
        } else if (code == KeyCode.DELETE || code == KeyCode.BACK_SPACE) {
            stopCapture();
            presenters.changes().set(vm.actionId(), Optional.empty(), this::changed, this::fail);
        } else {
            Optional<String> text = ShortcutKeys.fromEvent(event);
            if (text.isEmpty()) {
                return;
            }
            stopCapture();
            try {
                presenters.changes().set(vm.actionId(), Optional.of(Shortcut.parse(text.get())), this::changed,
                        this::fail);
            } catch (InvalidKeybindingException e) {
                fail(new ErrorVm(e.code(), e.params()));
            }
        }
    }

    private void stopCapture() {
        if (capturing == null) {
            return;
        }
        capturing.removeEventFilter(KeyEvent.KEY_PRESSED, captureFilter);
        capturing.focusedProperty().removeListener(focusLoss);
        capturing.setText(textBefore);
        capturing = null;
    }

    private void changed() {
        Nodes.show(problem, false);
        onChanged.run();
        refresh();
    }

    private void fail(ErrorVm error) {
        String text;
        if ("conflictsWith".equals(error.params().get("reason")) && error.params().containsKey("with")) {
            String other = entries.stream().map(entry -> entry.action())
                    .filter(action -> action.id().equals(error.params().get("with"))).findFirst()
                    .map(mapper::label).orElse(error.params().get("with"));
            text = messages.get("settings.keybindings.conflict", other);
        } else {
            text = codes.describe(error.code(), error.params());
        }
        problem.setText(text);
        Nodes.show(problem, true);
    }
}
