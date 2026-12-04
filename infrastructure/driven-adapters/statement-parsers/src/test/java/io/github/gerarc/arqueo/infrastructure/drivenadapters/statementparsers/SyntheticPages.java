package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds small synthetic documents for parser tests: every line is a y and pairs of (x, text), so a test states
 * only the layout facts the parser reads. All values in the tests that use it are invented.
 */
public final class SyntheticPages {

    public static final String SHA = "0".repeat(64);

    private SyntheticPages() {
    }

    /** One line of words at a height: {@code line(30.0, 40.0, "a", 90.0, "b")}. */
    public static List<TextWord> line(double y, Object... xAndText) {
        List<TextWord> words = new ArrayList<>();
        for (int i = 0; i < xAndText.length; i += 2) {
            String text = (String) xAndText[i + 1];
            words.add(new TextWord(text, ((Number) xAndText[i]).doubleValue(), y, text.length() * 6.0, 9.0));
        }
        return words;
    }

    @SafeVarargs
    public static PageContent page(int number, double width, double height, List<TextWord>... lines) {
        List<TextWord> words = new ArrayList<>();
        for (List<TextWord> line : lines) {
            words.addAll(line);
        }
        return new PageContent(number, width, height, words);
    }

    public static ExtractedDocument document(PageContent... pages) {
        return new ExtractedDocument(SHA, List.of(pages));
    }

    /** The same document with the FIRST word whose text is {@code oldText} replaced: the test must name a unique word. */
    public static ExtractedDocument replace(ExtractedDocument document, String oldText, String newText) {
        List<PageContent> pages = new ArrayList<>();
        boolean done = false;
        for (PageContent page : document.pages()) {
            List<TextWord> words = new ArrayList<>();
            for (TextWord word : page.words()) {
                if (!done && word.text().equals(oldText)) {
                    words.add(new TextWord(newText, word.x(), word.y(), newText.length() * 6.0, word.height()));
                    done = true;
                } else {
                    words.add(word);
                }
            }
            pages.add(new PageContent(page.pageNumber(), page.width(), page.height(), words));
        }
        if (!done) {
            throw new IllegalArgumentException("no word '" + oldText + "' to replace");
        }
        return new ExtractedDocument(document.sha256(), pages);
    }

    /** The same document with the word {@code oldText} found at height {@code y} replaced (texts repeat across lines). */
    public static ExtractedDocument replaceAt(ExtractedDocument document, double y, String oldText, String newText) {
        List<PageContent> pages = new ArrayList<>();
        boolean done = false;
        for (PageContent page : document.pages()) {
            List<TextWord> words = new ArrayList<>();
            for (TextWord word : page.words()) {
                if (!done && word.text().equals(oldText) && Math.abs(word.y() - y) < 0.05) {
                    words.add(new TextWord(newText, word.x(), word.y(), newText.length() * 6.0, word.height()));
                    done = true;
                } else {
                    words.add(word);
                }
            }
            pages.add(new PageContent(page.pageNumber(), page.width(), page.height(), words));
        }
        if (!done) {
            throw new IllegalArgumentException("no word '" + oldText + "' at y=" + y);
        }
        return new ExtractedDocument(document.sha256(), pages);
    }
}
