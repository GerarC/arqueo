package io.github.gerarc.arqueo.domain.transfer.spi;

import io.github.gerarc.arqueo.domain.transfer.model.TransferMatch;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Writes of internal-transfer matches. */
public interface TransferMatchCommandPort {

    /** Stores new matches in one transaction. */
    void saveNew(List<TransferMatch> matches, Instant at);

    /** Marks the match as removed, version + 1; the row stays so the pair is never recreated. */
    void markRemoved(UUID matchId, Instant at);
}
