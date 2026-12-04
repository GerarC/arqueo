package io.github.gerarc.arqueo.uikit.component.organism.model;

import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.util.Objects;

/**
 * What a row shows when the tree uses {@link #rowContent}: an optional round avatar with a short text, a primary
 * line, an optional muted secondary line and an optional muted pill at the right.
 *
 * @param primary      the main text (bold)
 * @param secondary    a smaller muted second line, or null
 * @param avatarText   the initial or short text inside the avatar, or null for no avatar
 * @param avatarTone   the colour of the avatar (null means neutral)
 * @param trailingText the text of the pill at the right (a count, for instance), or null
 */
public record RowContent(String primary, String secondary, String avatarText, Tone avatarTone,
        String trailingText) {

    public RowContent {
        Objects.requireNonNull(primary, "primary");
    }
}
