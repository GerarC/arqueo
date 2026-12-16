package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.Label;

/** A label for secondary text (notes, hints, counts), in the muted text colour. */
public final class MutedLabel extends Label {

    public MutedLabel(String text) {
        super(text);
        getStyleClass().add("uk-muted");
    }

    public MutedLabel(String text, boolean wrap) {
        this(text);
        setWrapText(wrap);
    }
}
