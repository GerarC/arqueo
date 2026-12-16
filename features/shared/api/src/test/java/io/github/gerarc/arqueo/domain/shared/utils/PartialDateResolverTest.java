package io.github.gerarc.arqueo.domain.shared.utils;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PartialDateResolverTest {

    private static final LocalDate FROM = LocalDate.of(2025, 12, 31);
    private static final LocalDate TO = LocalDate.of(2026, 3, 31);

    @Test
    void givesDecemberTheYearBeforeAndJanuaryTheYearAfterWhenThePeriodCrossesTheNewYear() {
        assertThat(PartialDateResolver.resolve(31, 12, FROM, TO)).isEqualTo(LocalDate.of(2025, 12, 31));
        assertThat(PartialDateResolver.resolve(2, 1, FROM, TO)).isEqualTo(LocalDate.of(2026, 1, 2));
        assertThat(PartialDateResolver.resolve(31, 3, FROM, TO)).isEqualTo(LocalDate.of(2026, 3, 31));
    }

    @Test
    void usesTheSingleYearOfAPeriodInsideOneYear() {
        LocalDate from = LocalDate.of(2026, 6, 30);
        LocalDate to = LocalDate.of(2026, 9, 30);

        assertThat(PartialDateResolver.resolve(1, 7, from, to)).isEqualTo(LocalDate.of(2026, 7, 1));
        assertThat(PartialDateResolver.resolve(30, 6, from, to)).isEqualTo(LocalDate.of(2026, 6, 30));
    }

    @Test
    void rejectsDatesOutsideThePeriod() {
        assertThatThrownBy(() -> PartialDateResolver.resolve(15, 5, FROM, TO))
                .isInstanceOfSatisfying(DomainException.class,
                        e -> assertThat(e.code()).isEqualTo("parse.dateOutsidePeriod"));
    }

    @Test
    void rejectsImpossibleDates() {
        assertThatThrownBy(() -> PartialDateResolver.resolve(31, 2, FROM, TO))
                .isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> PartialDateResolver.resolve(1, 13, FROM, TO))
                .isInstanceOf(DomainException.class);
    }

    @Test
    void rejectsDatesThatFitSeveralYears() {
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);

        assertThatThrownBy(() -> PartialDateResolver.resolve(15, 6, from, to))
                .isInstanceOfSatisfying(DomainException.class,
                        e -> assertThat(e.code()).isEqualTo("parse.dateAmbiguous"));
    }
}
