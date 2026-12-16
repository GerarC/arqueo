package io.github.gerarc.arqueo.application.taxentry.usecase;

import io.github.gerarc.arqueo.application.taxentry.utils.TaxEntryValidation;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.taxentry.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryCommandPort;

import java.util.Objects;
import java.util.UUID;

/** Adds a manual entry after validating it: a concept, an amount that is not negative, short texts. */
public final class AddTaxEntryUseCase implements AddTaxEntryServicePort {

    private final System.Logger log = System.getLogger(AddTaxEntryUseCase.class.getName());

    private final TaxEntryCommandPort commands;
    private final ClockPort clock;

    public AddTaxEntryUseCase(TaxEntryCommandPort commands, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public TaxEntry addTaxEntry(AddTaxEntryCommand command) {
        TaxEntryValidation.check(command.concept(), command.reference(), command.amount());
        TaxEntry entry = new TaxEntry(UUID.randomUUID(), command.year(), command.block(), command.concept().strip(),
                command.amount(), command.reference().strip());
        commands.save(entry, clock.now());
        log.log(System.Logger.Level.INFO, "Tax entry {0} added to block {1}, year {2}", entry.id(), entry.block(),
                entry.year());
        return entry;
    }
}
