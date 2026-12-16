package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.Label;

/** The title of a page section. */
public final class SectionTitle extends Label {

    public SectionTitle(String text) {
        super(text);
        getStyleClass().add("uk-section-title");
    }
}
