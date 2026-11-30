package io.github.gerarc.arqueo.uikit.component.molecule;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChipConstants.REMOVE_SYMBOL;

import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/** A small rounded tag with a text and a button that removes it. The texts are already translated. */
public final class Chip extends HBox {

    /**
     * @param text          what the chip says
     * @param removeTooltip the tooltip of the remove button
     * @param onRemove      what removing the chip does
     */
    public Chip(String text, String removeTooltip, Runnable onRemove) {
        super(4);
        getStyleClass().add("uk-chip");
        setAlignment(Pos.CENTER_LEFT);
        Label label = new Label(text);
        Button remove = new Button(REMOVE_SYMBOL);
        remove.getStyleClass().add("uk-chip-remove");
        remove.setFocusTraversable(false);
        remove.setOnAction(event -> onRemove.run());
        QuickTooltip.install(remove, removeTooltip);
        getChildren().addAll(label, remove);
    }
}
