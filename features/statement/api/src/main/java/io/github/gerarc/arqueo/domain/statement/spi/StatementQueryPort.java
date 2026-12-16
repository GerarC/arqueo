package io.github.gerarc.arqueo.domain.statement.spi;

import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.util.List;

/** Reads of stored statements. */
public interface StatementQueryPort {

    /** Summaries of every live (not soft-deleted) statement. */
    List<StatementOverview> findOverviews();

    /**
     * Rebuilds the stored statements of the document with this file hash, in document order (one per currency
     * section); empty when the document was not imported.
     */
    List<Statement> findBySha256(String sha256);
}
