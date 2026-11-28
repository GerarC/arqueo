package io.github.gerarc.arqueo.domain.extraction.utils;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import java.util.ArrayList;
import java.util.List;

/**
 * Numbers the lines of a document the way every parser must, so that the page and line stored in a
 * {@code SourceRef} can always be found again: lines are grouped with {@link LineGrouper#DEFAULT_Y_TOLERANCE}
 * and counted from 1 on each page.
 */
public final class DocumentLines {

    private DocumentLines() {
    }

    public static List<NumberedLine> of(ExtractedDocument document) {
        List<NumberedLine> lines = new ArrayList<>();
        for (PageContent page : document.pages()) {
            lines.addAll(ofPage(page));
        }
        return lines;
    }

    public static List<NumberedLine> ofPage(PageContent page) {
        List<TextLine> grouped = LineGrouper.group(page.words());
        List<NumberedLine> lines = new ArrayList<>(grouped.size());
        for (int i = 0; i < grouped.size(); i++) {
            lines.add(new NumberedLine(page.pageNumber(), i + 1, grouped.get(i)));
        }
        return lines;
    }

    /** Comparison key of the whole line (see {@link TextNormalizer#key(String)}). */
    public static String key(TextLine line) {
        return TextNormalizer.key(line.words().stream().map(TextWord::text).toList());
    }
}
