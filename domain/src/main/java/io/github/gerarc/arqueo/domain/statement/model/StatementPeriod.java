package io.github.gerarc.arqueo.domain.statement.model;

import java.time.LocalDate;
import java.util.Objects;

/** The days a statement covers, both ends inclusive. */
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
}
