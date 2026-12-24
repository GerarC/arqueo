package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;

import java.time.LocalDate;
import java.util.Objects;

/**
 * The days whose movements a statement lists, both ends inclusive. It is not the date of the opening balance: when a
 * document prints the previous closing date as its start, the parser moves the start to the next day, so two
 * consecutive statements never share a day.
 */
public record StatementPeriod(LocalDate from, LocalDate to) {

    public StatementPeriod {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("period ends before it starts");
        }
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(from) && !date.isAfter(to);
    }

    public boolean overlaps(DateRange range) {
        return !this.from.isAfter(range.to()) && !this.to.isBefore(range.from());
    }
}
