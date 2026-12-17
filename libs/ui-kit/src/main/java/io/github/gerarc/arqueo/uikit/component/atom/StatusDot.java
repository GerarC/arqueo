package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.shape.Circle;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.StatusDotConstants.RADIUS;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.StatusDotConstants.STYLE_CLASS;

/**
 * A small filled circle coloured by a {@link Tone}: the quiet way to show a status next to a name. The colour alone
 * says nothing to a screen reader, so pass a description of the status (already translated) when the dot stands alone.
 */
public final class StatusDot extends Circle {

    private final ObjectProperty<Tone> tone = new SimpleObjectProperty<>(this, "tone");

    public StatusDot(Tone tone) {
        this(tone, null);
    }

    /** @param description what the status is, read by screen readers; null when the text beside the dot says it */
    public StatusDot(Tone tone, String description) {
        super(RADIUS);
        getStyleClass().add(STYLE_CLASS);
        this.tone.addListener((observable, previous, current) -> Tone.applyTo(this, current));
        this.tone.set(tone == null ? Tone.NEUTRAL : tone);
        if (description != null) {
            setAccessibleText(description);
        }
    }

    public ObjectProperty<Tone> toneProperty() {
        return tone;
    }

    public Tone getTone() {
        return tone.get();
    }

    public void setTone(Tone value) {
        tone.set(value == null ? Tone.NEUTRAL : value);
    }
}
