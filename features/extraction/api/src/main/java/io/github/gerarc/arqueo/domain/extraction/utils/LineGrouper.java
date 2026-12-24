package io.github.gerarc.arqueo.domain.extraction.utils;

import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static io.github.gerarc.arqueo.domain.extraction.utils.constants.LineGrouperConstants.DEFAULT_Y_TOLERANCE;

/**
 * Groups words into lines by vertical position. Columns are then assigned by the {@code x} of each word,
 * never by position in a plain-text dump
 */
public final class LineGrouper {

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
        Objects.requireNonNull(words, "words");
        if (Double.isNaN(yTolerance) || yTolerance < 0)
            throw new IllegalArgumentException("yTolerance must not be negative");
        if (words.isEmpty()) return List.of();

        List<TextWord> sorted = words.stream()
                .sorted(Comparator.comparingDouble(TextWord::y).thenComparingDouble(TextWord::x))
                .toList();

        List<TextLine> lines = new ArrayList<>();
        List<TextWord> current = new ArrayList<>();
        double sumOfY = 0;

        for (TextWord word : sorted) {
            if (!current.isEmpty()) {
                double averageY = sumOfY / current.size();
                if (word.y() - averageY > yTolerance) {
                    lines.add(toLine(current, sumOfY));
                    current = new ArrayList<>();
                    sumOfY = 0;
                }
            }
            current.add(word);
            sumOfY += word.y();
        }
        lines.add(toLine(current, sumOfY));
        return List.copyOf(lines);
    }

    private static TextLine toLine(List<TextWord> words, double sumOfY) {
        List<TextWord> byX = new ArrayList<>(words);
        byX.sort(Comparator.comparingDouble(TextWord::x));
        return new TextLine(sumOfY / words.size(), byX);
    }
}
