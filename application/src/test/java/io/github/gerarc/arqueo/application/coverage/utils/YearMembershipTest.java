package io.github.gerarc.arqueo.application.coverage.utils;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class YearMembershipTest {

    private static LocalDate d(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }

    @Test
    void aStatementCrossingNewYearBelongsToBothYears() {
        StatementPeriod period = new StatementPeriod(d(2024, 12, 15), d(2025, 1, 14));

        assertThat(YearMembership.yearsOf(period)).containsExactly(2024, 2025);
        assertThat(YearMembership.touches(period, 2024)).isTrue();
        assertThat(YearMembership.touches(period, 2025)).isTrue();
        assertThat(YearMembership.touches(period, 2026)).isFalse();
    }

    @Test
    void aStatementInsideOneYearBelongsOnlyToThatYear() {
        StatementPeriod period = new StatementPeriod(d(2025, 3, 1), d(2025, 3, 31));

        assertThat(YearMembership.yearsOf(period)).containsExactly(2025);
        assertThat(YearMembership.touches(period, 2024)).isFalse();
        assertThat(YearMembership.touches(period, 2025)).isTrue();
        assertThat(YearMembership.touches(period, 2026)).isFalse();
    }

    @Test
    void yearRangeIsTheWholeCalendarYear() {
        assertThat(YearMembership.yearRange(2025)).isEqualTo(new DateRange(d(2025, 1, 1), d(2025, 12, 31)));
    }

    @Test
    void clippingACrossingRangeKeepsOnlyThePartInsideEachYear() {
        DateRange range = new DateRange(d(2024, 12, 15), d(2025, 1, 14));

        assertThat(YearMembership.clip(range, 2025)).contains(new DateRange(d(2025, 1, 1), d(2025, 1, 14)));
        assertThat(YearMembership.clip(range, 2024)).contains(new DateRange(d(2024, 12, 15), d(2024, 12, 31)));
    }

    @Test
    void clippingARangeThatIsInsideTheYearLeavesItUnchanged() {
        DateRange range = new DateRange(d(2025, 2, 10), d(2025, 2, 20));

        assertThat(YearMembership.clip(range, 2025)).contains(range);
    }

    @Test
    void clippingARangeOutsideTheYearGivesNothing() {
        assertThat(YearMembership.clip(new DateRange(d(2023, 1, 1), d(2023, 2, 1)), 2025)).isEmpty();
    }

    @Test
    void yearEndIsCoveredWhenAPeriodContainsDecember31OfThatYear() {
        List<StatementPeriod> periods = List.of(new StatementPeriod(d(2024, 12, 15), d(2025, 1, 14)));

        assertThat(YearMembership.coversYearEnd(periods, 2024)).isTrue();
        assertThat(YearMembership.coversYearEnd(periods, 2025)).isFalse();
    }

    @Test
    void yearEndIsNotCoveredWhenThePeriodsStopBeforeDecember31() {
        List<StatementPeriod> periods = List.of(new StatementPeriod(d(2025, 11, 1), d(2025, 12, 30)));

        assertThat(YearMembership.coversYearEnd(periods, 2025)).isFalse();
    }

    @Test
    void yearEndIsNotCoveredWithoutAnyPeriod() {
        assertThat(YearMembership.coversYearEnd(List.of(), 2025)).isFalse();
    }
}
