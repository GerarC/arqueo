package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import io.github.gerarc.arqueo.pluginapi.domain.parser.model.LineText;
import java.util.List;

/**
 * One page, already grouped into lines (words that share a vertical position, left to right).
 *
 * @param number 1-based page number
 * @param lines  the lines from top to bottom
 */
public record PageText(int number, List<LineText> lines) {

    public PageText {
        lines = List.copyOf(lines);
    }
}
