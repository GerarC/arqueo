package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.InboxWindow;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.PaletteCommands;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.PanelLayout;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.SidePanels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.TopBar;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.ViewSwitcher;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.ViewPrinter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiMenuEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsSection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSidePanel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiTopBarItem;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiWorkbench;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.PluginViewHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiViewIds;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.uikit.component.molecule.DropOverlay;
import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import io.github.gerarc.arqueo.uikit.component.organism.CommandPalette;
import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import io.github.gerarc.arqueo.uikit.component.template.AppShell;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.dnd.FileDrop;
import io.github.gerarc.arqueo.uikit.util.window.WindowChrome;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiActionIds.LEFT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiActionIds.PALETTE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiActionIds.PLUGIN_VIEW_PREFIX;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiActionIds.RIGHT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiActionIds.VIEW_PREFIX;

/**
 * The one window of the application: only the frame. It lays out what the UI plugins contribute (views, side panels,
 * top bar controls, tools menu, bottom bar), keeps the scope they obey and answers what they ask of the window. A
 * language change builds a new instance, which attaches to the same presenters and state.
 */
final class MainWindow implements UiHost {

    private final Messages messages;
    private final Parent root;
    private final Presenters presenters;
    private final Map<Class<?>, Object> windowState;
    private final SupportedLanguage language;
    private final Consumer<SupportedLanguage> onLanguageChosen;
    private final PanelLayout panels = new PanelLayout();
    private final ViewSwitcher switcher;
    private final StackPane centerHost = new StackPane();
    private final List<UiModule> uiModules;
    private final Map<String, UiViewSlot> uiViews = new HashMap<>();
    private final Map<String, UiModule> uiModuleOfView = new HashMap<>();
    private final Map<String, Runnable> uiActions = new HashMap<>();
    /** The user plugin views come from the modules, so the menu always lists the running ones. */
    private final Supplier<List<PluginViewHost>> pluginViewHosts;
    /** Holds the health pill; a tone change builds a new badge instead of restyling the old one. */
    private final StackPane healthPill = new StackPane();
    private final ToastHost toasts = new ToastHost();
    private final CommandPalette palette;
    private PaletteCommands paletteCommands;
    private InboxWindow inbox;
    private UiScope lastScope;

    MainWindow(Messages messages, DisplayFormats formats, boolean demo, SupportedLanguage current,
            Consumer<SupportedLanguage> onLanguageChosen, Presenters presenters, Map<Class<?>, Object> windowState,
            Stage stage) {
        this.messages = messages;
        this.language = current;
        this.onLanguageChosen = onLanguageChosen;
        this.presenters = presenters;
        this.windowState = windowState;

        showHealth(messages.get("health.checking"), Tone.NEUTRAL);
        UiContext uiContext = new UiContext(messages, formats, new EnumLabels(messages, presenters.services().statementFormats()::listStatementFormats),
                this::accountLabel,
                new CategoryNames(messages), presenters.background(), presenters.writer(), presenters.ui(), this);
        uiModules = presenters.uiModules().stream().map(factory -> factory.create(uiContext)).toList();
        for (UiModule module : uiModules) {
            module.views().forEach(view -> {
                uiViews.put(view.id(), view);
                uiModuleOfView.put(view.id(), module);
            });
            uiActions.putAll(module.actions());
        }
        List<UiTopBarItem> topBarItems = uiModules.stream().flatMap(module -> module.topBar().stream()).toList();
        List<UiMenuEntry> toolEntries = uiModules.stream().flatMap(module -> module.toolsMenu().stream()).toList();
        Node bottomBar = uiModules.stream().map(UiModule::bottomBar).flatMap(Optional::stream).findFirst()
                .orElseGet(Region::new);
        List<Consumer<List<Path>>> fileDrops = uiModules.stream().map(UiModule::fileDrop)
                .filter(Objects::nonNull).toList();
        List<Node> sidebars = uiModules.stream().map(UiModule::sidebar).flatMap(Optional::stream).toList();
        Optional<UiSidePanel> rightPanel = uiModules.stream().map(UiModule::rightPanel).flatMap(Optional::stream)
                .findFirst();
        pluginViewHosts = () -> uiModules.stream().flatMap(module -> module.pluginViews().stream()).toList();

        switcher = new ViewSwitcher(messages, centerHost, new ArrayList<>(uiViews.values()), this::updateScopeLabel,
                this::reloadSummary, pluginViewHosts.get());
        List<UiViewSlot> menuOrder = switcher.views();
        for (int position = 0; position < menuOrder.size(); position++) {
            presenters.registerViewAction().register(VIEW_PREFIX + menuOrder.get(position).id(),
                    menuOrder.get(position).title(), position);
        }
        ObservableValue<String> paletteHint = uiModules.stream().map(UiModule::paletteHint).flatMap(Optional::stream)
                .findFirst().orElseGet(() -> new SimpleStringProperty(""));
        Region bar = TopBar.build(messages, windowTitle(demo), healthPill, topBarItems,
                TopBar.tools(messages, toolEntries), paletteHint, this::openPalette, panels, stage);
        AppShell shell = new AppShell(bar, SidePanels.navigationPanel(messages, switcher, sidebars, panels),
                SidePanels.leftRail(messages, switcher, panels), center(), rightPanel.map(this::region)
                        .orElseGet(Region::new),
                SidePanels.rightRail(messages, panels, rightPanel.map(UiSidePanel::badge)
                        .orElseGet(() -> new SimpleIntegerProperty(0))),
                region(bottomBar));
        DropOverlay overlay = new DropOverlay(messages.get("import.dropOverlay"));
        StackPane stack = overlay.over(shell);
        StackPane.setAlignment(toasts, Pos.BOTTOM_RIGHT);
        palette = new CommandPalette(messages.get("palette.prompt"), messages.get("palette.empty"));
        stack.getChildren().addAll(toasts, palette);
        FileDrop.install(stack, overlay, paths -> fileDrops.forEach(drop -> drop.accept(paths)));
        stack.getStyleClass().add("arqueo-window-root");
        WindowChrome.install(stage, stack, bar);
        root = stack;
        uiModules.forEach(module -> module.attach(stack));
        paletteCommands = new PaletteCommands(messages, toasts, switcher, panels, this::printView,
                () -> moreCommands(toolEntries));
        panels.install(shell, stack);
        switcher.addViewListener(panels::closeDrawers);
        uiModules.forEach(UiModule::start);
        uiModules.forEach(UiModule::ready);
    }

    private Region region(UiSidePanel panel) {
        return region(panel.content());
    }

    private Region region(Node node) {
        return node instanceof Region region ? region : new StackPane(node);
    }

    Parent root() {
        return root;
    }

    String windowTitle(boolean demo) {
        return demo ? messages.get("app.title.demo") : messages.get("app.title");
    }

    /** Asks for the years and accounts; the answer arrives through the navigation. */
    void loadNavigation() {
        workbench().ifPresent(UiWorkbench::loadNavigation);
    }

    private Optional<UiWorkbench> workbench() {
        return uiModules == null ? Optional.empty() : uiModules.stream().filter(UiWorkbench.class::isInstance)
                .map(UiWorkbench.class::cast).findFirst();
    }

    private Optional<String> accountLabel(UUID accountId) {
        return workbench().flatMap(workbench -> workbench.accountLabel(accountId));
    }

    private void updateScopeLabel() {
        // Modules that listen are told which view the user opened (only its id).
        String opened = switcher.plugin().map(PluginViewHost::id).orElse(switcher.viewId());
        uiModules.forEach(module -> module.viewShown(opened));
    }

    /** The commands the UI plugins add to the palette: their own commands and the tools menu. */
    private List<Command> moreCommands(List<UiMenuEntry> toolEntries) {
        List<Command> more = new ArrayList<>(uiModules.stream().flatMap(module -> module.commands().stream()).toList());
        String actions = messages.get("palette.group.action");
        more.add(new Command(actions, messages.get("inbox.title"), this::openInbox));
        toolEntries.stream().sorted(Comparator.comparingInt(UiMenuEntry::order))
                .forEach(entry -> more.add(new Command(actions, entry.title(), entry.action())));
        return more;
    }

    private void openInbox() {
        if (inbox == null) {
            inbox = new InboxWindow(messages,
                    () -> uiModules.stream().flatMap(module -> module.pending().stream()).toList(), this::owner);
        }
        inbox.open();
    }

    private void showHealth(String text, Tone tone) {
        io.github.gerarc.arqueo.uikit.component.atom.Badge badge = new io.github.gerarc.arqueo.uikit.component.atom.Badge(text, tone);
        badge.setCursor(javafx.scene.Cursor.HAND);
        badge.setOnMouseClicked(event -> openInbox());
        Tooltip.install(badge, new Tooltip(messages.get("health.tooltip")));
        healthPill.getChildren().setAll(badge);
    }

    /** The modules that read on every change of the scope (the audit feeds the health pill) read it now. */
    private void loadEagerModules(UiScope scope) {
        uiModules.stream().filter(UiModule::eager).forEach(module -> module.load(scope));
    }

    /** Asks the view on screen for the current scope, unless it reads on every change anyway. */
    private void reloadSummary() {
        UiModule module = uiModuleOfView.get(switcher.viewId());
        if (module != null && !module.eager() && lastScope != null) {
            module.load(lastScope);
        }
    }

    // ------------------------------------------------------------------------------------------ UiHost

    @Override
    public void scopeChanged(UiScope scope) {
        lastScope = scope;
        loadEagerModules(scope);
        reloadSummary();
    }

    @Override
    public String viewId() {
        return switcher.viewId();
    }

    @Override
    public void showView(String viewId) {
        switcher.select(viewId);
    }

    @Override
    public void foldRightPanel() {
        panels.right(false);
    }

    /** Shows the state of the data in the health pill and the badge of the Audit view. */
    @Override
    public void health(int alerts, boolean severe) {
        showHealth(alerts == 0 ? messages.get("health.ok") : messages.get("health.alerts", alerts),
                alerts == 0 ? Tone.SUCCESS : severe ? Tone.DANGER : Tone.WARNING);
    }

    @Override
    public void badge(String entry, String text) {
        switcher.setBadge(entry, text);
    }

    @Override
    public Window owner() {
        return root.getScene() == null ? null : root.getScene().getWindow();
    }

    @Override
    public void open(String action) {
        Runnable run = uiActions.get(action);
        if (run != null) {
            run.run();
        }
    }

    @Override
    public void dataChanged() {
        workbench().ifPresent(UiWorkbench::dataChanged);
    }

    @Override
    public void inspect(UUID movementId, UUID accountId, LocalDate date) {
        workbench().ifPresent(workbench -> workbench.inspect(movementId, accountId, date));
    }

    @Override
    public void drillDown(YearMonth month, FlowKind kind) {
        workbench().ifPresent(workbench -> workbench.drillDown(month, kind));
    }

    @Override
    public void classify(String description) {
        uiModules.forEach(module -> module.classify(description));
    }

    @Override
    public void drillDownSeries(String description, Optional<UUID> category, FlowKind kind) {
        workbench().ifPresent(workbench -> workbench.drillDownSeries(description, category, kind));
    }

    @Override
    public void drillDownDates(DateRange range) {
        workbench().ifPresent(workbench -> workbench.drillDownDates(range));
    }

    @Override
    public void showAll() {
        workbench().ifPresent(UiWorkbench::showAll);
    }

    @Override
    public void drillDown(FlowKind kind) {
        workbench().ifPresent(workbench -> workbench.drillDown(kind));
    }

    @Override
    public void drillDownCategory(Optional<UUID> category, DateRange range) {
        workbench().ifPresent(workbench -> workbench.drillDownCategory(category, range));
    }

    /** After an import every view that depends on what is stored reads it again. */
    @Override
    public void importFinished() {
        reloadSummary();
        uiModules.forEach(UiModule::refresh);
    }

    /** What each shortcut action does in this window: its own actions and those of the modules. */
    @Override
    public Map<String, Runnable> actions() {
        Map<String, Runnable> handlers = new HashMap<>();
        handlers.put(PALETTE, this::openPalette);
        handlers.put(LEFT_PANEL, panels::toggleLeft);
        handlers.put(RIGHT_PANEL, panels::toggleRight);
        handlers.putAll(uiActions);
        for (UiViewSlot view : switcher.views()) {
            handlers.put(VIEW_PREFIX + view.id(), () -> switcher.select(view.id()));
        }
        for (PluginViewHost view : pluginViewHosts.get()) {
            handlers.put(PLUGIN_VIEW_PREFIX + view.id(), () -> switcher.select(view));
        }
        return handlers;
    }

    /** The user plugins started or stopped: the modules refresh what depends on them, then the menu lists the views. */
    @Override
    public void pluginViewsChanged() {
        uiModules.forEach(UiModule::pluginsChanged);
        switcher.setPlugins(pluginViewHosts.get());
    }

    @Override
    public <T> T service(Class<T> type) {
        Object state = windowState.get(type);
        return state != null ? type.cast(state) : presenters.services().uiService(type);
    }

    @Override
    public <T extends UiModule> Optional<T> module(Class<T> type) {
        return uiModules.stream().filter(type::isInstance).map(type::cast).findFirst();
    }

    @Override
    public SupportedLanguage language() {
        return language;
    }

    @Override
    public void chooseLanguage(SupportedLanguage chosen) {
        onLanguageChosen.accept(chosen);
    }

    @Override
    public List<UiSettingsSection> settingsSections() {
        return uiModules.stream().flatMap(module -> module.settingsSections().stream()).toList();
    }

    @Override
    public List<UiSettingsPage> settingsPages() {
        return uiModules.stream().flatMap(module -> module.settingsPages().stream()).toList();
    }

    @Override
    public void toast(String text, Tone tone) {
        toasts.show(text, tone);
    }

    // ------------------------------------------------------------------------------------ the frame

    private void openPalette() {
        palette.open(paletteCommands.commands());
    }

    /** Shows one of the views in the centre, as if the user had chosen it in the menu. */
    void selectView(String viewId) {
        switcher.select(viewId);
    }

    /** Developer screenshots: shows the plugin view with that id. */
    void selectPluginView(String id) {
        pluginViewHosts.get().stream().filter(view -> view.id().equals(id)).findFirst().ifPresent(switcher::select);
    }

    /** Prints what the centre shows (see {@link ViewPrinter}) and tells the user how it ended. */
    private void printView() {
        Node content = switcher.current();
        switch (ViewPrinter.print(content, owner())) {
            case NO_PRINTER -> toasts.show(messages.get("print.noPrinter"), Tone.WARNING);
            case DONE -> toasts.show(messages.get("print.done"), Tone.SUCCESS);
            case FAILED -> toasts.show(messages.get("print.failed"), Tone.DANGER);
            case CANCELLED -> {
                // The user closed the dialog: nothing to say.
            }
        }
    }

    private Region center() {
        List<Node> headers = uiModules.stream().map(UiModule::workspaceHeader).flatMap(Optional::stream).toList();
        List<Node> overlays = uiModules.stream().map(UiModule::overlay).flatMap(Optional::stream).toList();
        // What modules slide over the centre (the inspector) sits at its right side.
        StackPane centerStack = new StackPane(centerHost);
        centerStack.getChildren().addAll(overlays);
        overlays.forEach(overlay -> StackPane.setAlignment(overlay, Pos.CENTER_RIGHT));
        centerStack.getStyleClass().add("uk-sheet");
        VBox box = new VBox(8);
        VBox top = new VBox(8);
        top.getChildren().addAll(headers);
        // What is said above the content never touches the panels or the edge of the window.
        top.setPadding(new Insets(0, 12, 0, 12));
        box.getChildren().add(top);
        box.getChildren().add(centerStack);
        box.setPadding(new Insets(12, 0, 0, 0));
        box.getStyleClass().add("arqueo-center");
        VBox.setVgrow(centerStack, Priority.ALWAYS);
        return box;
    }
}
