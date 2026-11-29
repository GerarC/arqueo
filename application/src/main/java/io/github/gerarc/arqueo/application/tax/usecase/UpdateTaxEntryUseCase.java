package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.application.tax.utils.TaxEntryValidation;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.tax.api.UpdateTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.UpdateTaxEntryCommand;
import io.github.gerarc.arqueo.domain.tax.spi.TaxEntryCommandPort;
import java.util.Objects;

/** Changes a manual entry after the same validation as a new one. */
public final class UpdateTaxEntryUseCase implements UpdateTaxEntryServicePort {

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
        return entry;
    }
}
