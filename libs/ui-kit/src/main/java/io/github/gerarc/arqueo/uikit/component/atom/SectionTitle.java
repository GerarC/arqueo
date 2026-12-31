package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.layout.Region;
import javafx.scene.control.Label;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.SectionTitleConstants.STYLE_CLASS;

/** The title of a page section. */
public final class SectionTitle extends Label {

    public SectionTitle(String text) {
        super(text);
        getStyleClass().add(STYLE_CLASS);
        setWrapText(true);
        setMinHeight(Region.USE_PREF_SIZE);
    }
}
