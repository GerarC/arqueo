package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiMenuEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiTopBarItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.SearchLauncher;
import io.github.gerarc.arqueo.uikit.component.molecule.WindowControls;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.beans.value.ObservableValue;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants.TopBarConstants.SEARCH_COMPACT_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants.MainWindowConstants.COMPACT_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants.MainWindowConstants.PHONE_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants.TopBarConstants.*;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;

/**
 * The top bar, which is also the title bar of the frameless window. From left to right: the title (it shrinks when
 * the window is narrow), the search launcher in the middle, then the health pill, the import menu (the main action),
 * the tools menu, the privacy toggle and the window controls.
 */
public final class TopBar {

    /** The tools menu sits here: items before it come before the menu, the others after. */
    public static final int TOOLS_ORDER = 50;

    private TopBar() {
    }

    public static Region build(Messages messages, String windowTitle, Region healthPill, List<UiTopBarItem> items,
            MenuButton tools, ObservableValue<String> searchHint, Runnable openPalette, PanelLayout panels, Stage stage) {
        Label title = new Label(windowTitle);
        title.getStyleClass().add("uk-app-title");
        title.setMinWidth(TITLE_MIN_WIDTH);

        SearchLauncher search = new SearchLauncher(messages.get("toolbar.search"), searchHint, openPalette);
        search.setMinWidth(SEARCH_MIN_WIDTH);
        search.setPrefWidth(SEARCH_PREF_WIDTH);
        search.setMaxWidth(SEARCH_MAX_WIDTH);

        WindowControls controls = new WindowControls(stage, messages.get("window.minimize"),
                messages.get("window.maximize"), messages.get("window.restore"), messages.get("window.close"));
        List<Node> actions = new ArrayList<>();
        items.stream().filter(item -> item.order() < TOOLS_ORDER).sorted(Comparator.comparingInt(UiTopBarItem::order))
                .forEach(item -> actions.add(item.node()));
        actions.add(tools);
        items.stream().filter(item -> item.order() >= TOOLS_ORDER).sorted(Comparator.comparingInt(UiTopBarItem::order))
                .forEach(item -> actions.add(item.node()));
        // Only the title and the search shrink in a narrow window; the actions always show their whole text.
        keepWidth(healthPill);
        actions.stream().filter(Region.class::isInstance).map(Region.class::cast).forEach(TopBar::keepWidth);
        keepWidth(controls);

        IconButton menu = new IconButton(Icon.PANEL_LEFT, messages.get("panel.left.expand"));
        menu.setOnAction(event -> panels.toggleLeft());
        IconButton filters = new IconButton(Icon.FILTERS, messages.get("panel.right.expand"));
        filters.setOnAction(event -> panels.toggleRight());

        HBox actionsBar = new HBox(M, healthPill);
        actionsBar.getChildren().addAll(actions);
        actionsBar.setAlignment(Pos.CENTER_LEFT);
        List<Node> overflowed = new ArrayList<>();
        overflowed.add(healthPill);
        overflowed.addAll(actions);
        MenuButton more = OverflowMenu.of(messages.get("toolbar.more"), overflowed);

        HBox bar = new HBox(M, menu, title, grow(), search, grow(), actionsBar, filters, more, controls);
        bar.setAlignment(Pos.CENTER_LEFT);
        // In a narrow window the title goes (the task bar has it) and the search shrinks to its icon and key, so
        // the actions and the window buttons stay inside. On a phone only the essentials are left: the menu, the
        // search, the filters, one menu with everything else and the close button. The window width is asked: the
        // bar is never under its own minimum.
        stage.widthProperty().addListener((observable, previous, width) -> {
            compact(bar, title, search, width.doubleValue() < COMPACT_WIDTH);
            boolean phone = width.doubleValue() < PHONE_WIDTH;
            Nodes.show(menu, phone);
            Nodes.show(filters, phone);
            Nodes.show(more, phone);
            Nodes.show(actionsBar, !phone);
            controls.setCloseOnly(phone);
            search.setIconOnly(phone);
            if (phone) {
                search.setMinWidth(Region.USE_PREF_SIZE);
                search.setPrefWidth(Region.USE_COMPUTED_SIZE);
            }
        });
        Nodes.show(menu, false);
        Nodes.show(filters, false);
        Nodes.show(more, false);
        bar.getStyleClass().addAll("uk-toolbar", "arqueo-top-bar");
        return bar;
    }

    /** The work windows and Settings share one menu instead of buttons that would not fit a narrow window. */
    public static MenuButton tools(Messages messages, List<UiMenuEntry> entries) {
        MenuButton menu = new MenuButton(messages.get("toolbar.tools"));
        entries.stream().sorted(Comparator.comparingInt(UiMenuEntry::order)).forEach(entry -> {
            MenuItem item = new MenuItem(entry.title());
            item.setOnAction(event -> entry.action().run());
            menu.getItems().add(item);
        });
        return menu;
    }

    private static void compact(HBox bar, Label title, Region search, boolean narrow) {
        Nodes.show(title, !narrow);
        search.setMinWidth(narrow ? SEARCH_COMPACT_WIDTH : SEARCH_MIN_WIDTH);
        search.setPrefWidth(narrow ? SEARCH_COMPACT_WIDTH : SEARCH_PREF_WIDTH);
        bar.setSpacing(narrow ? S : M);
    }

    private static void keepWidth(Region... nodes) {
        for (Region node : nodes) {
            node.setMinWidth(Region.USE_PREF_SIZE);
        }
    }

    private static Region grow() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }
}
