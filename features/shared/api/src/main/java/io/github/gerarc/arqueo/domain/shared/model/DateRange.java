package io.github.gerarc.arqueo.domain.shared.model;

import java.time.LocalDate;
import java.util.Objects;

/** A run of days, both ends inclusive. */
public record DateRange(LocalDate from, LocalDate to) {

    public DateRange {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("range ends before it starts");
        }
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(from) && !date.isAfter(to);
    }

    public boolean canMergeWith(DateRange next) {
        return !next.from.isAfter(this.to.plusDays(1));
    }

    public DateRange merge(DateRange other) {
        return new DateRange(
                this.from.isBefore(other.from) ? this.from : other.from,
                this.to.isAfter(other.to) ? this.to : other.to);
    }

    public static DateRange ofYear(int year) {
        return new DateRange(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
    }

    public boolean overlaps(DateRange other) {
        return !this.from.isAfter(other.to) && !this.to.isBefore(other.from);
    }
}
