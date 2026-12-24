package io.github.gerarc.arqueo.application.data.service.impl;

import io.github.gerarc.arqueo.application.data.service.BatchGate;
import io.github.gerarc.arqueo.application.data.utils.PendingWrites;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.PendingWrite;
import io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import java.util.UUID;
import java.util.function.IntSupplier;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.MAX_BATCH_SIZE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.NEEDS_CONFIRMATION;

public final class DefaultBatchGate implements BatchGate {

    private final IntSupplier bulkThreshold;
    private final PendingWrites pending;
    private final ClockPort clock;

    /**
     * @param bulkThreshold a batch with more changes than this is held until the user confirms it (read on every call,
     *                      so the user's setting applies at once)
     * @param pending       where the held batches wait
     */
    public DefaultBatchGate(IntSupplier bulkThreshold, PendingWrites pending, ClockPort clock) {
        this.bulkThreshold = bulkThreshold;
        this.pending = pending;
        this.clock = clock;
    }

    @Override
    public void admit(SaveEntitiesCommand command) {
        if (command.size() > MAX_BATCH_SIZE) {
            throw new DataQueryException(BAD_VALUE, "batch");
        }
        if (command.size() > bulkThreshold.getAsInt()) {
            pending.hold(new PendingWrite(UUID.randomUUID(), clock.now(), command));
            throw new DataQueryException(NEEDS_CONFIRMATION, command.actor());
        }
    }
}
