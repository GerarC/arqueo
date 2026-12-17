package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.theme.Tone;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.BadgeConstants.STYLE_CLASS;

/** A small coloured pill with already-translated text; its colours come from its {@link Tone}. */
public final class Badge extends ToneLabel {

    public Badge(String text, Tone tone) {
        super(text, STYLE_CLASS, tone);
    }
}
