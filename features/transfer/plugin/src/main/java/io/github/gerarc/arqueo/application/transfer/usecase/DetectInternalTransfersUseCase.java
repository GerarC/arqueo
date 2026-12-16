package io.github.gerarc.arqueo.application.transfer.usecase;

import io.github.gerarc.arqueo.application.transfer.utils.TransferMatcher;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.model.TransferDetectionResult;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatch;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatchStatus;
import io.github.gerarc.arqueo.domain.transfer.model.TransferPair;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchCommandPort;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchQueryPort;
import io.github.gerarc.arqueo.domain.transfer.utils.constants.TransferMatchConstants;

import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.UUID;

/** Finds the new internal transfers and registers them as active matches. */
public final class DetectInternalTransfersUseCase implements DetectInternalTransfersServicePort {

    private final System.Logger log = System.getLogger(DetectInternalTransfersUseCase.class.getName());

    private final TransferMatchCommandPort commands;
    private final TransferMatchQueryPort queries;
    private final ClockPort clock;

    public DetectInternalTransfersUseCase(TransferMatchCommandPort commands, TransferMatchQueryPort queries,
            ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public TransferDetectionResult detectInternalTransfers() {
        List<TransferPair> pairs = TransferMatcher.match(queries.findUnmatchedCandidates(),
                queries.findExistingPairs());
        List<TransferMatch> matches = pairs.stream()
                .map(pair -> new TransferMatch(UUID.randomUUID(), pair.outflowMovementId(),
                        pair.inflowMovementId(), TransferMatchConstants.RULE_SAME_DAY_SAME_AMOUNT,
                        TransferMatchStatus.ACTIVE))
                .toList();
        if (!matches.isEmpty()) {
            commands.saveNew(matches, clock.now());
        }
        int active = queries.findActive(OptionalInt.empty()).size();
        log.log(System.Logger.Level.INFO, "Internal transfers detected: {0} created, {1} active", matches.size(),
                active);
        return new TransferDetectionResult(matches.size(), active);
    }
}
