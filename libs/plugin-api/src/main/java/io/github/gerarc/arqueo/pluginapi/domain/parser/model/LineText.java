package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.WordText;
import java.util.List;
import java.util.stream.Collectors;

/**
 * One line of a page. Its page and number are what a {@link Position} stores.
 *
 * @param number 1-based line number within its page
 * @param words  the words, left to right
 */
public record LineText(int number, List<WordText> words) {

    public LineText {
        words = List.copyOf(words);
    }

    /** The words joined with single spaces. */
    public String text() {
        return words.stream().map(WordText::text).collect(Collectors.joining(" "));
    }
}
