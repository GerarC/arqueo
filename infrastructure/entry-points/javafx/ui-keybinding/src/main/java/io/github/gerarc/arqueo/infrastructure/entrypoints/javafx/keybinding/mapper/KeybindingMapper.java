package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.mapper;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.ViewModeLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.ShortcutKeys;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.viewmodel.KeybindingVm;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_LEFT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PALETTE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PRIVACY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_RIGHT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_SETTINGS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.VIEW_ACTION_PREFIX;

/** Turns the actions with their shortcuts into what the shortcuts card shows. */
public final class KeybindingMapper {

    private final Messages messages;

    public KeybindingMapper(Messages messages) {
        this.messages = messages;
    }

    public List<KeybindingVm> map(List<KeybindingEntry> entries) {
        return entries.stream().map(entry -> new KeybindingVm(entry.action().id(), label(entry.action()),
                entry.shortcut().map(ShortcutKeys::display).orElse(""), entry.customized())).toList();
    }

    /** The label of an action by its id: the window's own actions are known here, others bring their title. */
    public String label(KeybindingAction action) {
        String actionId = action.id();
        return switch (actionId) {
            case ACTION_PALETTE -> messages.get("keybinding.action.palette");
            case ACTION_LEFT_PANEL -> messages.get("palette.panel.left");
            case ACTION_RIGHT_PANEL -> messages.get("palette.panel.right");
            case ACTION_PRIVACY -> messages.get("palette.privacy");
            case ACTION_SETTINGS -> messages.get("settings.action.open");
            default -> viewLabel(actionId).orElseGet(() -> action.title().orElse(actionId));
        };
    }

    private Optional<String> viewLabel(String actionId) {
        if (!actionId.startsWith(VIEW_ACTION_PREFIX)) {
            return Optional.empty();
        }
        for (ViewMode view : ViewMode.builtIn()) {
            if (actionId.equals(VIEW_ACTION_PREFIX + view.name().toLowerCase(Locale.ROOT))) {
                return Optional.of(ViewModeLabels.view(messages, view));
            }
        }
        return Optional.empty();
    }
}
