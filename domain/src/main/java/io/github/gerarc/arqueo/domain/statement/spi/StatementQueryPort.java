package io.github.gerarc.arqueo.domain.statement.spi;

import io.github.gerarc.arqueo.domain.statement.model.SourceDocument;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import java.util.List;
import java.util.Optional;

/** Reads of stored statements. */
public interface StatementQueryPort {

    /** Summaries of every live (not soft-deleted) statement. */
    List<StatementOverview> findOverviews();

    /** Rebuilds the stored statement of the document with this file hash, if it was imported. */
    Optional<SourceDocument> findBySha256(String sha256);
}
