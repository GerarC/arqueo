package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Label;

/**
 * A small change indicator such as "+21%", coloured by its {@link Tone}. It is the only kind of coloured chip the
 * application uses next to figures: the sign of a change is the one place colour carries information.
 */
public final class DeltaChip extends Label {

    private final ObjectProperty<Tone> tone = new SimpleObjectProperty<>(this, "tone");

    public DeltaChip(String text, Tone tone) {
        super(text);
        getStyleClass().add("uk-delta");
        this.tone.addListener((observable, previous, current) -> Tone.applyTo(this, current));
        this.tone.set(tone == null ? Tone.NEUTRAL : tone);
    }

    public ObjectProperty<Tone> toneProperty() {
        return tone;
    }
}
