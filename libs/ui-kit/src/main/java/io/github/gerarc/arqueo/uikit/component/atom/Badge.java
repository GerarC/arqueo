package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Label;

/** A small coloured pill with already-translated text; its colours come from its {@link Tone}. */
public final class Badge extends Label {

    private final ObjectProperty<Tone> tone = new SimpleObjectProperty<>(this, "tone");

    public Badge(String text, Tone tone) {
        super(text);
        getStyleClass().add("uk-badge");
        this.tone.addListener((observable, previous, current) -> Tone.applyTo(this, current));
        this.tone.set(tone == null ? Tone.NEUTRAL : tone);
    }

    public ObjectProperty<Tone> toneProperty() {
        return tone;
    }

    public Tone getTone() {
        return tone.get();
    }

    public void setTone(Tone value) {
        tone.set(value);
    }
}
