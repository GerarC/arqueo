package io.github.gerarc.arqueo.domain.statement.spi;

import java.util.Optional;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.model.Statement;

import java.util.List;

/**
 * Strategy that turns the extracted content of one document format into the canonical model
 *. There is one implementation per format; none knows about the others.
 */
public interface StatementParser {

    /** Stable identifier of the format, e.g. {@code bancolombia-savings}. */
    String id();

    /**
     * The institution and product this parser reads, for the names on screen. Empty only for parsers of plugins
     * whose contract cannot say it.
     */
    default Optional<ParserFormat> format() {
        return Optional.empty();
    }

    /**
     * Raised by one only when the parser learns to extract more from the same documents: the files read with a lower
     * revision can then be read again (ADR 0032).
     */
    default int revision() {
        return 1;
    }

    /**
     * Decides from the document CONTENT (never the file name) whether this parser can read it. Cheap and
     * free of side effects.
     */
    boolean supports(ExtractedDocument document);

    /**
     * Reads the document, attaching a source reference to every figure and running the format's mandatory
     * reconciliation. Only reconciled documents are returned. A document yields one statement per currency section
     * (most formats have exactly one), never empty; the order of the list is the ordinal of each statement inside
     * the document.
     *
     * @throws io.github.gerarc.arqueo.domain.statement.exception.StatementParseException          if the
     *         layout is not what the parser expects
     * @throws io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException if the
     *         figures do not add up
     */
    List<Statement> parse(ExtractedDocument document);
}
