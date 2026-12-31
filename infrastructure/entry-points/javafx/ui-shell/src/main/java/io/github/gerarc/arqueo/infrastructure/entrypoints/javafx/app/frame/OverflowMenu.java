package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants.TopBarConstants.ICON_SIZE;

/**
 * One menu that stands for the controls of the top bar when they do not fit: each entry does what pressing the control
 * would do, so a module does not need to know about phones. The entries are read again every time the menu opens.
 */
public final class OverflowMenu {

    private OverflowMenu() {
    }

    public static MenuButton of(String name, List<Node> controls) {
        MenuButton menu = new MenuButton();
        menu.setGraphic(Icon.MORE.node(ICON_SIZE));
        menu.setTooltip(new Tooltip(name));
        menu.setAccessibleText(name);
        menu.getStyleClass().add("uk-overflow-menu");
        // A menu with nothing in it never opens, so there is always a placeholder to replace.
        menu.getItems().add(new MenuItem(name));
        menu.setOnShowing(event -> {
            List<MenuItem> items = new ArrayList<>();
            controls.forEach(control -> add(control, items));
            menu.getItems().setAll(items);
        });
        return menu;
    }

    private static void add(Node control, List<MenuItem> items) {
        if (!control.isVisible() || !control.isManaged()) {
            return;
        }
        switch (control) {
            case MenuButton button -> {
                Menu group = new Menu(button.getText());
                button.getItems().forEach(entry -> group.getItems().add(copy(entry)));
                items.add(group);
            }
            case ToggleButton toggle -> {
                CheckMenuItem item = new CheckMenuItem(toggle.getText());
                item.setSelected(toggle.isSelected());
                item.setOnAction(event -> toggle.fire());
                items.add(item);
            }
            case ButtonBase button -> {
                MenuItem item = new MenuItem(button.getText());
                item.setDisable(button.isDisabled());
                item.setOnAction(event -> button.fire());
                items.add(item);
            }
            case Label label when label.getOnMouseClicked() != null -> {
                MenuItem item = new MenuItem(label.getText());
                item.setOnAction(event -> label.getOnMouseClicked().handle(null));
                items.add(item);
            }
            case Parent parent -> parent.getChildrenUnmodifiable().forEach(child -> add(child, items));
            default -> {
            }
        }
    }

    private static MenuItem copy(MenuItem entry) {
        MenuItem item = new MenuItem(entry.getText());
        item.setDisable(entry.isDisable());
        item.setOnAction(event -> entry.fire());
        return item;
    }
}
