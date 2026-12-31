package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.Label;
import javafx.scene.layout.Region;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.MutedLabelConstants.STYLE_CLASS;

/** A label for secondary text (notes, hints, counts), in the muted text colour. */
public final class MutedLabel extends Label {

    public MutedLabel(String text) {
        super(text);
        getStyleClass().add(STYLE_CLASS);
    }

    public MutedLabel(String text, boolean wrap) {
        this(text);
        setWrapText(wrap);
        if (wrap) {
            // Without this a tight column shortens the note to one line and an ellipsis.
            setMinHeight(Region.USE_PREF_SIZE);
        }
    }
}
