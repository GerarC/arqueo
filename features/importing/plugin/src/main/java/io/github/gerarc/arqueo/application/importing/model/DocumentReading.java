package io.github.gerarc.arqueo.application.importing.model;

/** What reading one file gave: the parsed document, or the result that already closes the file. */
public sealed interface DocumentReading permits ReadDocument, UnreadDocument {
}
