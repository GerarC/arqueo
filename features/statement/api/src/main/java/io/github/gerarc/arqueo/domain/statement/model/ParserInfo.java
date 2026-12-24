package io.github.gerarc.arqueo.domain.statement.model;

/** The parser that reads a document: its stable id and how far it has learnt to read (ADR 0032). */
public record ParserInfo(String id, int revision) {
}
