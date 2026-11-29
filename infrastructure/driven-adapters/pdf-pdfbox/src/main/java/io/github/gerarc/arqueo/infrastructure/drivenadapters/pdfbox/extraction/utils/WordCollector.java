package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils;

import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

/**
 * Collects every word with its coordinates instead of producing plain text.
 *
 * <p>{@link PDFTextStripper} calls {@code writeString} once per word, with the glyph positions of that
 * word. Coordinates are the direction-adjusted ones, so they are correct on rotated pages.
 */
public final class WordCollector extends PDFTextStripper {

    private final List<PageContent> pages = new ArrayList<>();
    private List<TextWord> currentWords = new ArrayList<>();
    private int currentPageNumber;
    private double currentWidth;
    private double currentHeight;

    public WordCollector() {
        super();
        setSortByPosition(true);
    }

    public List<PageContent> pages() {
        return pages;
    }

    @Override
    protected void startPage(PDPage page) throws IOException {
        super.startPage(page);
        currentWords = new ArrayList<>();
        currentPageNumber = getCurrentPageNo();
        PDRectangle box = page.getCropBox();
        boolean rotated = page.getRotation() % 180 != 0;
        currentWidth = rotated ? box.getHeight() : box.getWidth();
        currentHeight = rotated ? box.getWidth() : box.getHeight();
    }

    @Override
    protected void endPage(PDPage page) throws IOException {
        pages.add(new PageContent(currentPageNumber, currentWidth, currentHeight, currentWords));
        super.endPage(page);
    }

    /**
     * PDFBox hands over runs of glyphs that may contain spaces (e.g. a whole description typed in one
     * string), so words are split here at whitespace glyphs, each keeping its own coordinates.
     */
    @Override
    protected void writeString(String text, List<TextPosition> positions) {
        StringBuilder word = new StringBuilder();
        TextPosition first = null;
        TextPosition last = null;
        double height = 0;
        for (TextPosition position : positions) {
            String glyph = position.getUnicode();
            if (glyph == null || glyph.isBlank()) {
                flush(word, first, last, height);
                word.setLength(0);
                first = null;
                last = null;
                height = 0;
                continue;
            }
            if (first == null) {
                first = position;
            }
            last = position;
            word.append(glyph);
            height = Math.max(height, position.getHeightDir());
        }
        flush(word, first, last, height);
    }

    private void flush(StringBuilder word, TextPosition first, TextPosition last, double height) {
        if (word.length() == 0 || first == null || last == null) {
            return;
        }
        double x = first.getXDirAdj();
        double right = last.getXDirAdj() + last.getWidthDirAdj();
        currentWords.add(new TextWord(word.toString(), x, first.getYDirAdj(), right - x, height));
    }
}
