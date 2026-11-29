package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.tax.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.tax.exception.InvalidTaxEntryException;
import io.github.gerarc.arqueo.domain.tax.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.spi.TaxEntryCommandPort;
import java.util.Objects;
import java.util.UUID;

/** Adds a manual entry after validating it: a concept, an amount that is not negative, short texts. */
public final class AddTaxEntryUseCase implements AddTaxEntryServicePort {

    /** Longest accepted concept or reference, in characters. */
    public static final int MAX_TEXT_LENGTH = 120;

    private final TaxEntryCommandPort commands;
    private final ClockPort clock;

    public AddTaxEntryUseCase(TaxEntryCommandPort commands, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public TaxEntry addTaxEntry(AddTaxEntryCommand command) {
        String concept = command.concept().strip();
        String reference = command.reference().strip();
        if (concept.isEmpty()) {
            throw InvalidTaxEntryException.blankConcept();
        }
        if (concept.length() > MAX_TEXT_LENGTH || reference.length() > MAX_TEXT_LENGTH) {
            throw InvalidTaxEntryException.tooLong(MAX_TEXT_LENGTH);
        }
        Money amount = command.amount();
        if (amount.amount().signum() < 0) {
            throw InvalidTaxEntryException.negativeAmount();
        }
        TaxEntry entry = new TaxEntry(UUID.randomUUID(), command.year(), command.block(), concept, amount, reference);
        commands.save(entry, clock.now());
        return entry;
    }
}
