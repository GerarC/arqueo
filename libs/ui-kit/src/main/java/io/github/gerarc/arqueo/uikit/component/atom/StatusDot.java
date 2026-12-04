package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.shape.Circle;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.StatusDotConstants.RADIUS;

/** A small filled circle coloured by a {@link Tone}: the quiet way to show a status next to a name. */
public final class StatusDot extends Circle {

    public StatusDot(Tone tone) {
        super(RADIUS);
        getStyleClass().add("uk-tone-dot");
        Tone.applyTo(this, tone == null ? Tone.NEUTRAL : tone);
    }
}
