package io.github.gerarc.arqueo.uikit.component.molecule;

import java.util.List;
import javafx.scene.Node;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchLauncherConstants.CAPTION_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchLauncherConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchLauncherConstants.KEYCAP_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchLauncherConstants.PRESSED;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchLauncherConstants.SHORTCUT_SEPARATOR;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchLauncherConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * Looks like a search field but is a button: a click, Enter or Space runs the given action (open the command
 * palette) and the keyboard shortcut that does the same (it can change while the window is open) is shown at its end,
 * so the shortcut can be discovered. It shows a pressed state and a focus border, and screen readers read it as a
 * button named after its prompt and shortcut.
 */
public final class SearchLauncher extends HBox {

    private final List<Node> words;

    /** Shows only the magnifier, for the narrowest windows. */
    public void setIconOnly(boolean only) {
        words.forEach(node -> {
            node.setVisible(!only);
            node.setManaged(!only);
        });
    }

    public SearchLauncher(String prompt, ObservableValue<String> shortcut, Runnable open) {
        super(S);
        getStyleClass().add(STYLE_CLASS);
        setAlignment(Pos.CENTER_LEFT);
        Label text = new MutedLabel(prompt);
        text.setMinWidth(0);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label key = new Label();
        key.textProperty().bind(shortcut);
        key.getStyleClass().addAll(KEYCAP_CLASS, CAPTION_CLASS);
        key.setMinWidth(Region.USE_PREF_SIZE);
        getChildren().addAll(Icon.SEARCH.node(ICON_SIZE), text, spacer, key);
        setAccessibleRole(AccessibleRole.BUTTON);
        setAccessibleText(prompt + SHORTCUT_SEPARATOR + shortcut.getValue());
        shortcut.addListener((observable, previous, current) -> setAccessibleText(prompt + SHORTCUT_SEPARATOR + current));
        setOnMouseClicked(event -> open.run());
        this.words = List.of(text, spacer, key);
        setFocusTraversable(true);
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                pseudoClassStateChanged(PRESSED, true);
                open.run();
                event.consume();
            }
        });
        setOnKeyReleased(event -> pseudoClassStateChanged(PRESSED, false));
    }
}
