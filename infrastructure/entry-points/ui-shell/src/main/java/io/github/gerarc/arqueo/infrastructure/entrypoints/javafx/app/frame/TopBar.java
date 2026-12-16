package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.ImportBarController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.controller.PrivacyController;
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

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants.TopBarConstants.*;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;

/**
 * The top bar, which is also the title bar of the frameless window. From left to right: the title (it shrinks when
 * the window is narrow), the search launcher in the middle, then the health pill, the import menu (the main action),
 * the tools menu, the privacy toggle and the window controls.
 */
public final class TopBar {

    private TopBar() {
    }

    public static Region build(Messages messages, String windowTitle, Region healthPill, PrivacyController privacy,
            ImportBarController importBar, ObservableValue<String> searchHint, Runnable openPalette, Runnable openTransfers,
            Runnable openClassification, Runnable openTax, Runnable openSettings, Stage stage) {
        Label title = new Label(windowTitle);
        title.getStyleClass().add("uk-app-title");
        title.setMinWidth(TITLE_MIN_WIDTH);

        SearchLauncher search = new SearchLauncher(messages.get("toolbar.search"), searchHint, openPalette);
        search.setMinWidth(SEARCH_MIN_WIDTH);
        search.setPrefWidth(SEARCH_PREF_WIDTH);
        search.setMaxWidth(SEARCH_MAX_WIDTH);

        Node importMenu = importBar.toolbarMenu();
        importMenu.getStyleClass().add("accent");
        MenuButton tools = tools(messages, openTransfers, openClassification, openTax, openSettings);
        WindowControls controls = new WindowControls(stage, messages.get("window.minimize"),
                messages.get("window.maximize"), messages.get("window.restore"), messages.get("window.close"));
        // Only the title and the search shrink in a narrow window; the actions always show their whole text.
        keepWidth(healthPill, (Region) importMenu, tools, privacy.button(), controls);

        HBox bar = new HBox(M, title, grow(), search, grow(), healthPill, importMenu, tools, privacy.button(),
                controls);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().addAll("uk-toolbar", "arqueo-top-bar");
        return bar;
    }

    /** The three work windows share one menu instead of three buttons that would not fit a narrow window. */
    private static MenuButton tools(Messages messages, Runnable openTransfers, Runnable openClassification,
            Runnable openTax, Runnable openSettings) {
        MenuItem transfers = new MenuItem(messages.get("transfers.action.open"));
        transfers.setOnAction(event -> openTransfers.run());
        MenuItem classification = new MenuItem(messages.get("classification.action.open"));
        classification.setOnAction(event -> openClassification.run());
        MenuItem tax = new MenuItem(messages.get("tax.action.open"));
        tax.setOnAction(event -> openTax.run());
        MenuItem settings = new MenuItem(messages.get("settings.action.open"));
        settings.setOnAction(event -> openSettings.run());
        return new MenuButton(messages.get("toolbar.tools"), null, transfers, classification, tax, settings);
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
