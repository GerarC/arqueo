package io.github.gerarc.arqueo.domain.extraction.utils;

import io.github.gerarc.arqueo.domain.extraction.model.*;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Numbers the lines of a document the way every parser must, so that the page and line stored in a
 * {@code SourceRef} can always be found again: lines are grouped with LineGrouper#DEFAULT_Y_TOLERANCE
 * and counted from 1 on each page.
 */
public final class DocumentLines {

    private DocumentLines() {
    }

    public static List<NumberedLine> of(ExtractedDocument document) {
        return document.pages().stream()
                .flatMap(page -> ofPage(page).stream())
                .toList();
    }

    public static List<NumberedLine> ofPage(PageContent page) {
        List<TextLine> grouped = LineGrouper.group(page.words());
        return IntStream.range(0, grouped.size())
                .mapToObj(i -> new NumberedLine(page.pageNumber(), i + 1, grouped.get(i)))
                .toList();
    }

    /** Comparison key of the whole line (see {@link TextNormalizer#key(String)}). */
    public static String key(TextLine line) {
        return TextNormalizer.key(line.words().stream().map(TextWord::text).toList());
    }
}
