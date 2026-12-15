package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.mapper;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.DocumentText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.LineText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.PageText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.WordText;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Turns an extracted document into the text a plugin parser reads. The lines are the ones of {@link DocumentLines}, so
 * the page and line numbers a plugin reports are the same ones the application stores as the source of a figure.
 */
public final class DocumentTextMapper {

    private DocumentTextMapper() {
    }

    public static DocumentText toContract(ExtractedDocument document) {
        Map<Integer, List<LineText>> byPage = new TreeMap<>();
        for (NumberedLine line : DocumentLines.of(document)) {
            List<WordText> words = new ArrayList<>();
            for (TextWord word : line.text().words()) {
                words.add(new WordText(word.text(), word.x(), word.y(), word.width(), word.height()));
            }
            byPage.computeIfAbsent(line.page(), page -> new ArrayList<>()).add(new LineText(line.number(), words));
        }
        List<PageText> pages = new ArrayList<>();
        byPage.forEach((number, lines) -> pages.add(new PageText(number, lines)));
        return new DocumentText(document.sha256(), pages);
    }
}
