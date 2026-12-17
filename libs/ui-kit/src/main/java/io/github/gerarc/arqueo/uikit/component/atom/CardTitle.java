package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.Label;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.CardTitleConstants.STYLE_CLASS;

/** The small title at the top of a card or a side panel. */
public final class CardTitle extends Label {

    public CardTitle(String text) {
        super(text);
        getStyleClass().add(STYLE_CLASS);
    }
}
