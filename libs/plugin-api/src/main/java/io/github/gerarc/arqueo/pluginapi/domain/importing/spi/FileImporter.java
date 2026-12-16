package io.github.gerarc.arqueo.pluginapi.domain.importing.spi;

import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;

import java.util.List;

/**
 * Reads statements from a file that is not a PDF (CSV, OFX, spreadsheets...). Arqueo gives the bytes, never the path.
 * What it returns goes through the same mandatory reconciliation as a parser: opening balance plus the movements must
 * equal the closing balance, or nothing is imported.
 */
public interface FileImporter {

    /**
     * @throws StatementFormatException when the content is not the format this importer expects
     */
    List<ParsedStatement> read(byte[] content);
}
