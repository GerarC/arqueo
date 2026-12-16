package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants.MainWindowConstants.RAIL_WIDTH;

import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.BuiltInTarget;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.PluginTarget;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ViewTarget;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.PluginViewHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.ViewModeLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.ActiveFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.NavigationController;
import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** The left panel (views and tree) and the two rails that stay at the edges while a panel is folded. */
public final class SidePanels {

    private SidePanels() {
    }

    public static Region navigationPanel(Messages messages, ViewSwitcher switcher, NavigationController navigation,
            PanelLayout panels) {
        Label heading = new Label(messages.get("sidebar.title"));
        heading.getStyleClass().addAll("uk-muted", "arqueo-sidebar-title");
        Label viewsHeading = new Label(messages.get("sidebar.views"));
        viewsHeading.getStyleClass().addAll("uk-muted", "arqueo-sidebar-title");
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        IconButton fold = new IconButton(Icon.PANEL_LEFT, messages.get("panel.left.collapse"));
        fold.setOnAction(event -> panels.left(false));
        HBox viewsHeader = new HBox(8, viewsHeading, headerSpacer, fold);
        viewsHeader.setAlignment(Pos.CENTER_LEFT);
        VBox nav = new VBox(8, viewsHeader, switcher.menu(), new Separator(), heading, navigation.root());
        VBox.setVgrow(navigation.root(), Priority.ALWAYS);
        nav.getStyleClass().add("uk-side-panel");
        nav.setMinWidth(200);
        nav.setPrefWidth(272);
        return nav;
    }

    /** What stays at the left edge while the left panel is folded: an unfold button and one icon per view. */
    public static Region leftRail(Messages messages, ViewSwitcher switcher, PanelLayout panels) {
        VBox rail = new VBox(4);
        rail.getStyleClass().addAll("uk-rail", "uk-rail-left");
        IconButton unfold = new IconButton(Icon.PANEL_LEFT, messages.get("panel.left.expand"));
        unfold.setOnAction(event -> panels.left(true));
        rail.getChildren().add(unfold);
        Map<ViewMode, IconButton> buttons = new EnumMap<>(ViewMode.class);
        for (ViewMode viewMode : ViewMode.builtIn()) {
            IconButton button = new IconButton(ViewModeLabels.icon(viewMode), ViewModeLabels.view(messages, viewMode));
            button.setOnAction(event -> switcher.select(viewMode));
            buttons.put(viewMode, button);
            rail.getChildren().add(button);
        }
        Map<PluginViewHost, IconButton> pluginButtons = new LinkedHashMap<>();
        VBox pluginRail = new VBox(4);
        rail.getChildren().add(pluginRail);
        Runnable listPlugins = () -> {
            pluginButtons.clear();
            for (PluginTarget plugin : switcher.plugins()) {
                IconButton button = new IconButton(ViewModeLabels.icon(ViewMode.PLUGIN), plugin.view().title());
                button.setOnAction(event -> switcher.select(plugin.view()));
                pluginButtons.put(plugin.view(), button);
            }
            pluginRail.getChildren().setAll(pluginButtons.values());
        };
        listPlugins.run();
        Runnable highlight = () -> {
            ViewTarget selected = switcher.menu().getSelected();
            buttons.forEach((viewMode, button) ->
                    button.setActive(selected instanceof BuiltInTarget built && built.mode() == viewMode));
            pluginButtons.forEach((view, button) ->
                    button.setActive(selected instanceof PluginTarget plugin && plugin.view() == view));
        };
        switcher.menu().selectedProperty().addListener((observable, previous, chosen) -> highlight.run());
        switcher.addPluginListener(() -> {
            listPlugins.run();
            highlight.run();
        });
        highlight.run();
        fixWidth(rail);
        return rail;
    }

    /** What stays at the right edge while the filters panel is folded: an unfold button with the filter count. */
    public static Region rightRail(Messages messages, PanelLayout panels, ActiveFiltersController activeFilters) {
        IconButton unfold = new IconButton(Icon.FILTERS, messages.get("panel.right.expand"));
        unfold.setOnAction(event -> panels.right(true));
        Label badge = new Label();
        badge.getStyleClass().add("uk-rail-badge");
        badge.setMouseTransparent(true);
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        activeFilters.countProperty().addListener((observable, previous, count) -> showCount(badge, count.intValue()));
        showCount(badge, activeFilters.countProperty().get());
        VBox rail = new VBox(4, new StackPane(unfold, badge));
        rail.getStyleClass().addAll("uk-rail", "uk-rail-right");
        fixWidth(rail);
        return rail;
    }

    private static void fixWidth(Region rail) {
        rail.setMinWidth(RAIL_WIDTH);
        rail.setPrefWidth(RAIL_WIDTH);
        rail.setMaxWidth(RAIL_WIDTH);
    }

    private static void showCount(Label badge, int count) {
        badge.setText(String.valueOf(count));
        Nodes.show(badge, count > 0);
    }
}
