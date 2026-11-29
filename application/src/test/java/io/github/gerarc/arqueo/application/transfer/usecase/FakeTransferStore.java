package io.github.gerarc.arqueo.application.transfer.usecase;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatch;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatchStatus;
import io.github.gerarc.arqueo.domain.transfer.model.TransferPair;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchCommandPort;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchQueryPort;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;

/**
 * In-memory store acting as both transfer ports. Live movements are given by the test; matches are kept with their
 * status, so a removed match stays and its pair is still known, as in the SQLite adapter.
 */
final class FakeTransferStore implements TransferMatchCommandPort, TransferMatchQueryPort {

    private static final String SHA = "e".repeat(64);

    private final List<TransferCandidate> movements = new ArrayList<>();
    private final Map<UUID, TransferMatch> matches = new LinkedHashMap<>();
    final List<Instant> savedAt = new ArrayList<>();
    final List<Integer> savedBatchSizes = new ArrayList<>();
    final List<Instant> removedAt = new ArrayList<>();

    FakeTransferStore withMovements(TransferCandidate... candidates) {
        movements.addAll(List.of(candidates));
        return this;
    }

    /** The match with this id, so a test can see its status. */
    TransferMatch match(UUID matchId) {
        return matches.get(matchId);
    }

    List<TransferMatch> allMatches() {
        return List.copyOf(matches.values());
    }

    private Set<UUID> activeMovementIds() {
        Set<UUID> used = new HashSet<>();
        for (TransferMatch match : matches.values()) {
            if (match.status() == TransferMatchStatus.ACTIVE) {
                used.add(match.outflowMovementId());
                used.add(match.inflowMovementId());
            }
        }
        return used;
    }

    @Override
    public void saveNew(List<TransferMatch> newMatches, Instant at) {
        newMatches.forEach(match -> matches.put(match.id(), match));
        savedAt.add(at);
        savedBatchSizes.add(newMatches.size());
    }

    @Override
    public void markRemoved(UUID matchId, Instant at) {
        TransferMatch match = matches.get(matchId);
        matches.put(matchId, new TransferMatch(match.id(), match.outflowMovementId(), match.inflowMovementId(),
                match.ruleCode(), TransferMatchStatus.REMOVED));
        removedAt.add(at);
    }

    @Override
    public List<TransferCandidate> findUnmatchedCandidates() {
        Set<UUID> used = activeMovementIds();
        return movements.stream().filter(candidate -> !used.contains(candidate.movementId())).toList();
    }

    @Override
    public Set<TransferPair> findExistingPairs() {
        Set<TransferPair> pairs = new HashSet<>();
        for (TransferMatch match : matches.values()) {
            pairs.add(new TransferPair(match.outflowMovementId(), match.inflowMovementId()));
        }
        return pairs;
    }

    @Override
    public List<InternalTransferView> findActive(OptionalInt year) {
        List<InternalTransferView> views = new ArrayList<>();
        for (TransferMatch match : matches.values()) {
            if (match.status() != TransferMatchStatus.ACTIVE) {
                continue;
            }
            TransferCandidate outflow = find(match.outflowMovementId());
            TransferCandidate inflow = find(match.inflowMovementId());
            if (year.isPresent() && outflow.date().getYear() != year.getAsInt()) {
                continue;
            }
            views.add(new InternalTransferView(match.id(), view(outflow), view(inflow)));
        }
        return views;
    }

    @Override
    public boolean exists(UUID matchId) {
        TransferMatch match = matches.get(matchId);
        return match != null && match.status() == TransferMatchStatus.ACTIVE;
    }

    private TransferCandidate find(UUID movementId) {
        return movements.stream().filter(c -> c.movementId().equals(movementId)).findFirst().orElseThrow();
    }

    private static MovementView view(TransferCandidate candidate) {
        return new MovementView(candidate.movementId(), candidate.accountId(), candidate.date(), candidate.amount(),
                "transferencia ejemplo", Optional.<Money>empty(), List.of(new SourceRef(SHA, 1, 1)));
    }
}
