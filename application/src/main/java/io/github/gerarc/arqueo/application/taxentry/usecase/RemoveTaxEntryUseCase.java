package io.github.gerarc.arqueo.application.taxentry.usecase;

import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.taxentry.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryCommandPort;

import java.util.Objects;
import java.util.UUID;

/** Removes a manual entry (soft delete). */
public final class RemoveTaxEntryUseCase implements RemoveTaxEntryServicePort {

    private final System.Logger log = System.getLogger(RemoveTaxEntryUseCase.class.getName());

    private final TaxEntryCommandPort commands;
    private final ClockPort clock;

    public RemoveTaxEntryUseCase(TaxEntryCommandPort commands, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void removeTaxEntry(UUID entryId) {
        commands.remove(entryId, clock.now());
        log.log(System.Logger.Level.INFO, "Tax entry {0} removed", entryId);
    }
}
