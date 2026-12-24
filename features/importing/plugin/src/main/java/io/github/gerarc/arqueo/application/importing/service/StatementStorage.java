package io.github.gerarc.arqueo.application.importing.service;

import io.github.gerarc.arqueo.domain.statement.model.ParserInfo;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.statement.model.Statement;

import java.util.List;

/** Stores the statements of a document. Callers check reconciliation first. */
public interface StatementStorage {

    /** Stores them together, noting the overlaps with what is already stored. */
    Imported save(String sha256, String parserId, int parserRevision, List<Statement> statements);

    /** Replaces the stored reading only if it holds exactly the stored movements; returns whether it did. */
    boolean replaceIfSameMovements(KnownDocument known, ParserInfo parser, List<Statement> statements);
}
