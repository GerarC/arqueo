package io.github.gerarc.arqueo.domain.extraction.model;

import java.util.List;

/**
 * Words that share (approximately) the same vertical position, ordered left to right.
 *
 * @param y     mean vertical position of the words (same convention as {@link TextWord#y()})
 * @param words the words of the line, ordered by {@code x}
 */
public record TextLine(double y, List<TextWord> words) {

    public TextLine {
        words = List.copyOf(words);
    }
}
