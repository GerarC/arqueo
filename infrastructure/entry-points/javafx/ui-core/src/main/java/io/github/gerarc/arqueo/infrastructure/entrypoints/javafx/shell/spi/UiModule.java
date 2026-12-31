package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSidePanel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiMenuEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiPendingItem;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsSection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiTopBarItem;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;

import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.Parent;

import java.nio.file.Path;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.PluginViewHost;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/** The views and actions one UI plugin gives a window and how the window keeps them up to date. */
public interface UiModule {

    /** The views this module fills; none by default. */
    default List<UiViewSlot> views() {
        return List.of();
    }

    /** Actions other parts of the window can run by id (a window to open, for example); none by default. */
    default Map<String, Runnable> actions() {
        return Map.of();
    }

    /** Whether the module reads its data on every change of the scope, even when none of its views is on screen. */
    default boolean eager() {
        return false;
    }

    /** What this module puts in the left panel under the view menu; nothing by default. */
    default Optional<Node> sidebar() {
        return Optional.empty();
    }

    /** The panel this module puts at the right edge; none by default. */
    default Optional<UiSidePanel> rightPanel() {
        return Optional.empty();
    }

    /** What this module shows above the centre; nothing by default. */
    default Optional<Node> workspaceHeader() {
        return Optional.empty();
    }

    /** What this module slides over the centre (a detail sheet); nothing by default. */
    default Optional<Node> overlay() {
        return Optional.empty();
    }

    /** Controls this module puts in the top bar; none by default. */
    default List<UiTopBarItem> topBar() {
        return List.of();
    }

    /** Entries this module adds to the tools menu (and the palette); none by default. */
    default List<UiMenuEntry> toolsMenu() {
        return List.of();
    }

    /** What this module shows under the views, along the bottom of the window; nothing by default. */
    default Optional<Node> bottomBar() {
        return Optional.empty();
    }

    /** Commands this module adds to the palette; none by default. */
    default List<Command> commands() {
        return List.of();
    }

    /** Cards this module adds to the general tab of Settings; none by default. */
    default List<UiSettingsSection> settingsSections() {
        return List.of();
    }

    /** Tabs this module adds to Settings; none by default. */
    default List<UiSettingsPage> settingsPages() {
        return List.of();
    }

    /** Files or folders dropped on the window; null when this module takes none. */
    default Consumer<List<Path>> fileDrop() {
        return null;
    }

    /** The window root exists: a module that decorates or listens to the whole window attaches here. */
    default void attach(Parent windowRoot) {
    }

    /** The hint the search launcher of the top bar shows (the shortcut of the palette), when this module knows it. */
    default Optional<ObservableValue<String>> paletteHint() {
        return Optional.empty();
    }

    /** A view came on screen (the id of a view of this or another module, or of a user plugin). */
    default void viewShown(String viewId) {
    }

    /** Views of user plugins this module lists in the menu after the built-in ones; none by default. */
    default List<PluginViewHost> pluginViews() {
        return List.of();
    }

    /** The user plugins started or stopped: whatever depends on them reads them again. */
    default void pluginsChanged() {
    }

    /** Shows the unclassified movements with this description; only the classification does something. */
    default void classify(String description) {
    }

    /** What this module knows is waiting for the user, as of its last read; nothing by default. */
    default List<UiPendingItem> pending() {
        return List.of();
    }

    /** Connects the module to its data; called once the window is built. */
    default void start() {
    }

    /** Every module started: read the first data and connect what listens to the others. */
    default void ready() {
    }

    /** The scope changed (or a view of this module came on screen): read the data again. */
    default void load(UiScope scope) {
    }

    /** Something the views show may have changed (an import, a rule): read the same scope again. */
    default void refresh() {
    }
}
