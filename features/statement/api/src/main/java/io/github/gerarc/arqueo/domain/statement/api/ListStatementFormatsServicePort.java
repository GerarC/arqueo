package io.github.gerarc.arqueo.domain.statement.api;

import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;

import java.util.Map;

/** What each parser now running reads, by parser id. */
public interface ListStatementFormatsServicePort {

    Map<String, ParserFormat> listStatementFormats();
}
