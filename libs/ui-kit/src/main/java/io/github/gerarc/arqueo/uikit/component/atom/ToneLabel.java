package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Label;

/** A short label coloured by its {@link Tone}; the base of the pills and chips (a missing tone counts as neutral). */
public abstract sealed class ToneLabel extends Label permits Badge, DeltaChip {

    private final ObjectProperty<Tone> tone = new SimpleObjectProperty<>(this, "tone");

    ToneLabel(String text, String styleClass, Tone tone) {
        super(text);
        getStyleClass().add(styleClass);
        // A status or a change is a few words: it is never cut.
        setMinWidth(USE_PREF_SIZE);
        this.tone.addListener((observable, previous, current) -> Tone.applyTo(this, current));
        this.tone.set(tone == null ? Tone.NEUTRAL : tone);
    }

    public final ObjectProperty<Tone> toneProperty() {
        return tone;
    }

    public final Tone getTone() {
        return tone.get();
    }

    public final void setTone(Tone value) {
        tone.set(value == null ? Tone.NEUTRAL : value);
    }
}
