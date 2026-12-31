package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.ProjectionPoint;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.ProjectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented balances and dates only. */
class RecurringMapperTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final LocalDate START = LocalDate.of(2025, 6, 1);
    private static final RecurringMapper MAPPER = new RecurringMapper(new Messages(SupportedLanguage.ENGLISH),
            new DisplayFormats(Locale.US), new CategoryNames(new Messages(SupportedLanguage.ENGLISH)));

    /** A projection of the given number of days; the balance of each day comes from the function. */
    private static RecurringReport report(int days, java.util.function.IntFunction<String> balanceOfDay) {
        List<ProjectionPoint> projection = new ArrayList<>();
        for (int day = 1; day <= days; day++) {
            projection.add(new ProjectionPoint(START.plusDays(day), Money.of(balanceOfDay.apply(day), "COP")));
        }
        return new RecurringReport(COP, List.of(), START, Money.of("1000", "COP"), projection, List.of());
    }

    @Test
    void projectionsAreCutAtEachHorizonAndTheHorizonsAreTheFiveChoices() {
        RecurringVm vm = MAPPER.map(report(40, day -> "100"));

        assertThat(vm.projections()).extracting(ProjectionVm::horizonDays)
                .containsExactly(30, 60, 90, 180, 360);
        assertThat(vm.projections().get(0).points()).hasSize(30);
        assertThat(vm.projections().get(1).points()).hasSize(40);
        assertThat(vm.projections().get(2).points()).hasSize(40);
        assertThat(vm.projections().get(4).points()).hasSize(40);
    }

    @Test
    void minimumAndNegativeDaysCountOnlyTheFirstHorizonPoints() {
        // Days 31 and 32 are negative: they fall outside the 30-day horizon.
        RecurringVm vm = MAPPER.map(report(40, day -> day == 31 || day == 32 ? "-50" : "100"));

        ProjectionVm thirty = vm.projections().get(0);
        ProjectionVm sixty = vm.projections().get(1);
        assertThat(thirty.minimum()).isEqualByComparingTo("100");
        assertThat(thirty.negativeDays()).isZero();
        assertThat(sixty.minimum()).isEqualByComparingTo("-50");
        assertThat(sixty.negativeDays()).isEqualTo(2);
    }
}
