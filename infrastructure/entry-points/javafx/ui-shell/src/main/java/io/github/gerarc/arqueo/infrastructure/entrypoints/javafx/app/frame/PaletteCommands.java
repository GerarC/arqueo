package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.ThemeLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.ThemePreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.ActiveFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** The commands of the palette (Ctrl+K): everything the window can do right now. */
public final class PaletteCommands {

    private final Messages messages;
    private final ToastHost toasts;
    private final ViewSwitcher switcher;
    private final PanelLayout panels;
    private final ActiveFiltersController activeFilters;
    private final Runnable openSettings;
    private final Runnable print;
    private final Runnable suggestAliases;
    private final Supplier<Optional<Runnable>> exportMovements;
    private final Supplier<List<Command>> more;

    /** @param exportMovements the export of the movements on screen, empty when none is on screen
     * @param more          commands of plugins and other late additions */
    public PaletteCommands(Messages messages, ToastHost toasts, ViewSwitcher switcher,
            PanelLayout panels, ActiveFiltersController activeFilters,
            Runnable openSettings, Runnable print,
            Runnable suggestAliases, Supplier<Optional<Runnable>> exportMovements, Supplier<List<Command>> more) {
        this.messages = messages;
        this.toasts = toasts;
        this.switcher = switcher;
        this.panels = panels;
        this.activeFilters = activeFilters;
        this.openSettings = openSettings;
        this.print = print;
        this.suggestAliases = suggestAliases;
        this.exportMovements = exportMovements;
        this.more = more;
    }

    public List<Command> commands() {
        String views = messages.get("palette.group.view");
        String actions = messages.get("palette.group.action");
        String themes = messages.get("palette.group.theme");
        List<Command> commands = new ArrayList<>();
        for (UiViewSlot slot : switcher.views()) {
            commands.add(new Command(views, slot.title(), () -> switcher.select(slot.id())));
        }
        for (var plugin : switcher.plugins()) {
            commands.add(new Command(views, plugin.view().title(), () -> switcher.select(plugin.view())));
        }
        commands.add(new Command(actions, messages.get("palette.panel.left"), panels::toggleLeft));
        commands.add(new Command(actions, messages.get("palette.panel.right"), panels::toggleRight));
        commands.add(new Command(actions, messages.get("filters.chip.clearAll"), activeFilters::clearAll));
        exportMovements.get().ifPresent(export ->
                commands.add(new Command(actions, messages.get("export.csv"), export)));
        commands.add(new Command(actions, messages.get("settings.action.open"), openSettings));
        commands.add(new Command(actions, messages.get("palette.print"), print));
        commands.add(new Command(actions, messages.get("palette.suggestAliases"), suggestAliases));
        for (ThemeVariant variant : ThemeManager.instance().available()) {
            commands.add(new Command(themes, ThemeLabels.theme(messages, variant), () -> {
                ThemeManager.instance().select(variant);
                new ThemePreference().save(variant);
                toasts.show(messages.get("palette.theme.done", ThemeLabels.theme(messages, variant)), Tone.SUCCESS);
            }));
        }
        commands.addAll(more.get());
        return commands;
    }
}
