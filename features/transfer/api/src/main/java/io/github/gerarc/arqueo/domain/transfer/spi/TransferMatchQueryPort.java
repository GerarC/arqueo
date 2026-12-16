package io.github.gerarc.arqueo.domain.transfer.spi;

import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferPair;

import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;

/** Pure reads of internal-transfer matches. */
public interface TransferMatchQueryPort {

    /** Every non-deleted movement, of any type, that is not in an active match. */
    List<TransferCandidate> findUnmatchedCandidates();

    /** Every pair already stored, active or removed. */
    Set<TransferPair> findExistingPairs();

    /**
     * The active matches whose movements still have a live source.
     *
     * @param year booking-date year of the pair, or empty for all years
     */
    List<InternalTransferView> findActive(OptionalInt year);

    /** Whether an active match with this id exists. */
    boolean exists(UUID matchId);
}
