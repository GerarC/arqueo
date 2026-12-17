package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChipConstants.REMOVE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChipConstants.REMOVE_ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChipConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * A small rounded tag with a text and a button that removes it (reachable with the keyboard). The texts are already
 * translated.
 */
public final class Chip extends HBox {

    /**
     * @param text          what the chip says
     * @param removeTooltip the tooltip and accessible name of the remove button
     * @param onRemove      what removing the chip does
     */
    public Chip(String text, String removeTooltip, Runnable onRemove) {
        super(XS);
        getStyleClass().add(STYLE_CLASS);
        setAlignment(Pos.CENTER_LEFT);
        Label label = new Label(text);
        IconButton remove = new IconButton(Icon.CLOSE, removeTooltip, REMOVE_ICON_SIZE);
        remove.getStyleClass().add(REMOVE_CLASS);
        remove.setOnAction(event -> onRemove.run());
        getChildren().addAll(label, remove);
    }
}
