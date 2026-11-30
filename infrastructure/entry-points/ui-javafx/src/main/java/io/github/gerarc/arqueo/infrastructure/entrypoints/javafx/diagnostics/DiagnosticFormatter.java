package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.DiagnosticFormatterConstants.COMPACT_DATE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.DiagnosticFormatterConstants.EMAIL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.DiagnosticFormatterConstants.LONG_DIGITS;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.LineGrouper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Formats extraction results for the developer diagnostic. This is a development tool, not user
 * interface, so its texts are intentionally not part of the translation bundles.
 *
 * <p>Masking hides long digit runs (ID, account and phone numbers) and e-mail addresses. It does NOT
 * hide names or addresses: only show pages that contain movements, or review locally with masking off.
 */
public final class DiagnosticFormatter {

    private DiagnosticFormatter() {
    }

    public static String mask(String text) {
        String withoutEmails = EMAIL.matcher(text).replaceAll("<email>");
        return LONG_DIGITS.matcher(withoutEmails).replaceAll(match ->
                COMPACT_DATE.matcher(match.group()).matches()
                        ? match.group()
                        : "#".repeat(match.group().length()));
    }

    public static String pageHeader(PageContent page, int lineCount) {
        return String.format(Locale.ROOT, "=== page %d (%.1f x %.1f) | %d words | %d lines ===",
                page.pageNumber(), page.width(), page.height(), page.words().size(), lineCount);
    }

    public static String formatLine(int lineNumber, TextLine line, boolean mask) {
        StringBuilder out = new StringBuilder(String.format(Locale.ROOT, "L%03d y=%.1f", lineNumber, line.y()));
        for (TextWord word : line.words()) {
            String text = mask ? mask(word.text()) : word.text();
            out.append(String.format(Locale.ROOT, " | x=%.1f(w%.1f) \"%s\"", word.x(), word.width(), text));
        }
        return out.toString();
    }

    /** Page header followed by every line of the page. */
    public static List<String> formatPage(PageContent page, double yTolerance, boolean mask) {
        List<TextLine> lines = LineGrouper.group(page.words(), yTolerance);
        List<String> out = new ArrayList<>();
        out.add(pageHeader(page, lines.size()));
        for (int i = 0; i < lines.size(); i++) {
            out.add(formatLine(i + 1, lines.get(i), mask));
        }
        return out;
    }

    /** Document hash prefix and one header per page, without any page content. */
    public static List<String> summary(ExtractedDocument document, double yTolerance) {
        List<String> out = new ArrayList<>();
        out.add("sha256=" + document.sha256().substring(0, 12) + "... | pages=" + document.pages().size());
        for (PageContent page : document.pages()) {
            out.add(pageHeader(page, LineGrouper.group(page.words(), yTolerance).size()));
        }
        return out;
    }
}
