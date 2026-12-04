package io.github.gerarc.arqueo.domain.coverage.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DateRangeTest {

    private static final DateRange RANGE =
            new DateRange(LocalDate.of(2025, 1, 10), LocalDate.of(2025, 1, 20));

    @Test
    void containsIncludesBothEndDays() {
        assertThat(RANGE.contains(LocalDate.of(2025, 1, 10))).isTrue();
        assertThat(RANGE.contains(LocalDate.of(2025, 1, 15))).isTrue();
        assertThat(RANGE.contains(LocalDate.of(2025, 1, 20))).isTrue();
    }

    @Test
    void containsRejectsTheDaysJustOutsideTheRange() {
        assertThat(RANGE.contains(LocalDate.of(2025, 1, 9))).isFalse();
        assertThat(RANGE.contains(LocalDate.of(2025, 1, 21))).isFalse();
    }

    @Test
    void aOneDayRangeContainsOnlyThatDay() {
        DateRange oneDay = new DateRange(LocalDate.of(2025, 3, 3), LocalDate.of(2025, 3, 3));

        assertThat(oneDay.contains(LocalDate.of(2025, 3, 3))).isTrue();
        assertThat(oneDay.contains(LocalDate.of(2025, 3, 4))).isFalse();
    }

    @Test
    void aRangeThatEndsBeforeItStartsIsRejected() {
        assertThatThrownBy(() -> new DateRange(LocalDate.of(2025, 2, 2), LocalDate.of(2025, 2, 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void missingEndsAreRejected() {
        assertThatThrownBy(() -> new DateRange(null, LocalDate.of(2025, 2, 1)))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DateRange(LocalDate.of(2025, 2, 1), null))
                .isInstanceOf(NullPointerException.class);
    }
}
