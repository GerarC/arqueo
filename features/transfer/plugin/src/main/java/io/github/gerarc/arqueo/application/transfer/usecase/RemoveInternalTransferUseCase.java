package io.github.gerarc.arqueo.application.transfer.usecase;

import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.transfer.api.RemoveInternalTransferServicePort;
import io.github.gerarc.arqueo.domain.transfer.exception.TransferMatchNotFoundException;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchCommandPort;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchQueryPort;

import java.util.Objects;
import java.util.UUID;

/** Marks an active match as removed so the pair is never created again. */
public final class RemoveInternalTransferUseCase implements RemoveInternalTransferServicePort {

    private final TransferMatchCommandPort commands;
    private final TransferMatchQueryPort queries;
    private final ClockPort clock;

    public RemoveInternalTransferUseCase(TransferMatchCommandPort commands, TransferMatchQueryPort queries,
            ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void removeInternalTransfer(UUID matchId) {
        if (!queries.exists(matchId)) {
            throw new TransferMatchNotFoundException(matchId);
        }
        commands.markRemoved(matchId, clock.now());
    }
}
