package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.Label;

/** The sentence a screen opens with: what its figures add up to. */
public final class ConclusionLabel extends Label {

    public ConclusionLabel(String text) {
        super(text);
        getStyleClass().add("uk-card-title");
        setWrapText(true);
    }
}
