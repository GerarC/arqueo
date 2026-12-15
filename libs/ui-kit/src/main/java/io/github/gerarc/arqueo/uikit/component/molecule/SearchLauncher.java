package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchLauncherConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * Looks like a search field but is a button: a click runs the given action (open the command palette) and the
 * keyboard shortcut that does the same (it can change while the window is open) is shown at its end, so the shortcut can be discovered.
 */
public final class SearchLauncher extends HBox {

    public SearchLauncher(String prompt, ObservableValue<String> shortcut, Runnable open) {
        super(S);
        getStyleClass().add("uk-search-launcher");
        setAlignment(Pos.CENTER_LEFT);
        Label text = new Label(prompt);
        text.getStyleClass().add("uk-muted");
        text.setMinWidth(0);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label key = new Label();
        key.textProperty().bind(shortcut);
        key.getStyleClass().addAll("uk-keycap", "uk-text-caption");
        key.setMinWidth(Region.USE_PREF_SIZE);
        getChildren().addAll(Icon.SEARCH.node(ICON_SIZE), text, spacer, key);
        setOnMouseClicked(event -> open.run());
        setFocusTraversable(true);
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                open.run();
            }
        });
    }
}
