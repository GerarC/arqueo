package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.theme.Tone;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.DeltaChipConstants.STYLE_CLASS;

/**
 * A small change indicator such as "+21%", coloured by its {@link Tone}. It is the only kind of coloured chip the
 * application uses next to figures: the sign of a change is the one place colour carries information, so the text
 * itself must show the sign too.
 */
public final class DeltaChip extends ToneLabel {

    public DeltaChip(String text, Tone tone) {
        super(text, STYLE_CLASS, tone);
    }
}
