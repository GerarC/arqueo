package io.github.gerarc.arqueo.domain.statement.spi;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.model.SourceDocument;

/**
 * Strategy that turns the extracted content of one document format into the canonical model
 * (ADR 0012). There is one implementation per format; none knows about the others.
 */
public interface StatementParser {

    /** Stable identifier of the format, e.g. {@code bancolombia-savings}. */
    String id();

    /**
     * Decides from the document CONTENT (never the file name) whether this parser can read it. Cheap and
     * free of side effects.
     */
    boolean supports(ExtractedDocument document);

    /**
     * Reads the document, attaching a source reference to every figure and running the format's mandatory
     * reconciliation. Only reconciled documents are returned.
     *
     * @throws io.github.gerarc.arqueo.domain.statement.exception.StatementParseException          if the
     *         layout is not what the parser expects
     * @throws io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException if the
     *         figures do not add up
     */
    SourceDocument parse(ExtractedDocument document);
}
