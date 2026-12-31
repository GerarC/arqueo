package io.github.gerarc.arqueo.pluginapi.domain.parser.spi;

import java.util.Optional;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParserFormat;
import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.DocumentText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import java.util.List;

/**
 * Reads one document format. Arqueo routes an imported document to the first parser whose {@link #supports} says yes,
 * then checks that the figures add up before it keeps anything.
 */
public interface StatementParser {

    /** A stable identifier, unique among parsers (for example {@code mybank-savings}). */
    String id();

    /** The institution and product this parser reads (contract 4). Empty shows the parser id. */
    default Optional<ParserFormat> format() {
        return Optional.empty();
    }

    /** Whether the document is in this format. Look at the content, never at a file name; it must be cheap. */
    boolean supports(DocumentText document);

    /**
     * The statements of the document, one per currency section (most formats have exactly one).
     *
     * @throws StatementFormatException when the layout is not the one this parser expects
     */
    List<ParsedStatement> parse(DocumentText document);
}
