package io.github.gerarc.arqueo.domain.extraction.utils;

import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Groups words into lines by vertical position. Columns are then assigned by the {@code x} of each word,
 * never by position in a plain-text dump (see ADR 0004).
 */
public final class LineGrouper {

    /**
     * Tolerance used everywhere lines are numbered for a {@code SourceRef}: the line number of a figure is only
     * meaningful with the grouping that produced it.
     */
    public static final double DEFAULT_Y_TOLERANCE = 2.0;

    private LineGrouper() {
    }

    public static List<TextLine> group(List<TextWord> words) {
        return group(words, DEFAULT_Y_TOLERANCE);
    }

    /**
     * @param words      words of one page
     * @param yTolerance maximum distance between a word and the mean {@code y} of its line
     * @return lines ordered top to bottom, each with its words ordered left to right
     */
    public static List<TextLine> group(List<TextWord> words, double yTolerance) {
        if (yTolerance < 0) {
            throw new IllegalArgumentException("yTolerance must not be negative");
        }
        List<TextWord> sorted = new ArrayList<>(words);
        sorted.sort(Comparator.comparingDouble(TextWord::y).thenComparingDouble(TextWord::x));

        List<TextLine> lines = new ArrayList<>();
        List<TextWord> current = new ArrayList<>();
        double sumOfY = 0;
        for (TextWord word : sorted) {
            if (!current.isEmpty() && word.y() - sumOfY / current.size() > yTolerance) {
                lines.add(toLine(current, sumOfY));
                current = new ArrayList<>();
                sumOfY = 0;
            }
            current.add(word);
            sumOfY += word.y();
        }
        if (!current.isEmpty()) {
            lines.add(toLine(current, sumOfY));
        }
        return lines;
    }

    private static TextLine toLine(List<TextWord> words, double sumOfY) {
        List<TextWord> byX = new ArrayList<>(words);
        byX.sort(Comparator.comparingDouble(TextWord::x));
        return new TextLine(sumOfY / words.size(), byX);
    }
}
