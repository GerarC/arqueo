package io.github.gerarc.arqueo.domain.importing.spi;

import io.github.gerarc.arqueo.domain.importing.model.*;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Writes of the importing feature, and the reads that decide a write. */
public interface DocumentCommandPort {

    /** The live document with this file hash, if any (a soft-deleted one counts as unknown). */
    Optional<KnownDocument> findBySha256(String sha256);

    /**
     * Live statements of the account, in this currency, whose period overlaps the given one. Statements of other
     * currencies are other ledgers of the account and never overlap.
     *
     * @param accountId deterministic id of the account ({@code FactIds.account})
     * @param currency  the currency of the ledger
     */
    List<OverlappingStatement> findOverlapping(UUID accountId, Currency currency, StatementPeriod period);

    /** Stores a document, all its statements and their movements in one transaction (all or nothing). */
    ImportCounts saveImported(DocumentImport document);

    /** Records a failed or unsupported document in one transaction; a repeated attempt updates it. */
    void saveRejected(DocumentRejection rejection);

    /** The movements each statement of the document holds, by statement ordinal and in row order. */
    List<List<UUID>> findMovementIds(UUID documentId);

    /**
     * Replaces the figures and positions of an imported document with a new reading of the same file and marks it as
     * read again. Movements, their classification and notes are not touched.
     */
    void replaceReading(DocumentImport reading);
}
