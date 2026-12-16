package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.ViewModeLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.ThemePreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.ActiveFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.ImportBarController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.controller.PrivacyController;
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
    private final PrivacyController privacy;
    private final PanelLayout panels;
    private final ImportBarController importBar;
    private final ActiveFiltersController activeFilters;
    private final Runnable openTransfers;
    private final Runnable openClassification;
    private final Runnable openTax;
    private final Runnable openSettings;
    private final Runnable print;
    private final Runnable suggestAliases;
    private final Supplier<Optional<Runnable>> exportMovements;
    private final Supplier<List<Command>> more;

    /** @param exportMovements the export of the movements on screen, empty when none is on screen
     * @param more          commands of plugins and other late additions */
    public PaletteCommands(Messages messages, ToastHost toasts, ViewSwitcher switcher, PrivacyController privacy,
            PanelLayout panels, ImportBarController importBar, ActiveFiltersController activeFilters,
            Runnable openTransfers, Runnable openClassification, Runnable openTax, Runnable openSettings, Runnable print,
            Runnable suggestAliases, Supplier<Optional<Runnable>> exportMovements, Supplier<List<Command>> more) {
        this.messages = messages;
        this.toasts = toasts;
        this.switcher = switcher;
        this.privacy = privacy;
        this.panels = panels;
        this.importBar = importBar;
        this.activeFilters = activeFilters;
        this.openTransfers = openTransfers;
        this.openClassification = openClassification;
        this.openTax = openTax;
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
        for (ViewMode viewMode : ViewMode.builtIn()) {
            commands.add(new Command(views, ViewModeLabels.view(messages, viewMode), () -> switcher.select(viewMode)));
        }
        for (var plugin : switcher.plugins()) {
            commands.add(new Command(views, plugin.view().title(), () -> switcher.select(plugin.view())));
        }
        commands.add(new Command(actions, messages.get("palette.privacy"),
                () -> privacy.enabledProperty().set(!privacy.enabledProperty().get())));
        commands.add(new Command(actions, messages.get("palette.panel.left"), panels::toggleLeft));
        commands.add(new Command(actions, messages.get("palette.panel.right"), panels::toggleRight));
        commands.add(new Command(actions, messages.get("transfers.action.open"), openTransfers));
        commands.add(new Command(actions, messages.get("classification.action.open"), openClassification));
        commands.add(new Command(actions, messages.get("tax.action.open"), openTax));
        commands.add(new Command(actions, messages.get("palette.import.files"), importBar::chooseFiles));
        commands.add(new Command(actions, messages.get("palette.import.folder"), importBar::chooseFolder));
        commands.add(new Command(actions, messages.get("filters.chip.clearAll"), activeFilters::clearAll));
        exportMovements.get().ifPresent(export ->
                commands.add(new Command(actions, messages.get("export.csv"), export)));
        commands.add(new Command(actions, messages.get("settings.action.open"), openSettings));
        commands.add(new Command(actions, messages.get("palette.print"), print));
        commands.add(new Command(actions, messages.get("palette.suggestAliases"), suggestAliases));
        for (ThemeVariant variant : ThemeManager.instance().available()) {
            commands.add(new Command(themes, ViewModeLabels.theme(messages, variant), () -> {
                ThemeManager.instance().select(variant);
                new ThemePreference().save(variant);
                toasts.show(messages.get("palette.theme.done", ViewModeLabels.theme(messages, variant)), Tone.SUCCESS);
            }));
        }
        commands.addAll(more.get());
        return commands;
    }
}
