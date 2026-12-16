package io.github.gerarc.arqueo.application.taxentry.usecase;

import io.github.gerarc.arqueo.application.taxentry.utils.TaxEntryValidation;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.taxentry.api.UpdateTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.taxentry.model.UpdateTaxEntryCommand;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryCommandPort;

import java.util.Objects;

/** Changes a manual entry after the same validation as a new one. */
public final class UpdateTaxEntryUseCase implements UpdateTaxEntryServicePort {

    private final System.Logger log = System.getLogger(UpdateTaxEntryUseCase.class.getName());

    private final TaxEntryCommandPort commands;
    private final ClockPort clock;

    public UpdateTaxEntryUseCase(TaxEntryCommandPort commands, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public TaxEntry updateTaxEntry(UpdateTaxEntryCommand command) {
        TaxEntryValidation.check(command.concept(), command.reference(), command.amount());
        TaxEntry entry = new TaxEntry(command.id(), command.year(), command.block(), command.concept().strip(),
                command.amount(), command.reference().strip());
        commands.update(entry, clock.now());
        log.log(System.Logger.Level.INFO, "Tax entry {0} updated in block {1}, year {2}", entry.id(), entry.block(),
                entry.year());
        return entry;
    }
}
