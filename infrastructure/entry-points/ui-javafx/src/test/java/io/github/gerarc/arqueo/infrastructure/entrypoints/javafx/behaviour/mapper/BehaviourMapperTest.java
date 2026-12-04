package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.BehaviourReport;
import io.github.gerarc.arqueo.domain.analytics.model.DailySpend;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.HeatCellVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.YearVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented amounts and dates only. */
class BehaviourMapperTest {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    @Test
    void levelsRunFromOneToFourAccordingToTheShareOfTheBiggestDay() {
        BigDecimal max = new BigDecimal("1000");

        assertThat(BehaviourMapper.level(new BigDecimal("1000"), max)).isEqualTo(4);
        assertThat(BehaviourMapper.level(new BigDecimal("500"), max)).isEqualTo(2);
        assertThat(BehaviourMapper.level(new BigDecimal("250"), max)).isEqualTo(1);
    }

    @Test
    void aDayWithTinySpendingIsLevelOneAndNoSpendingAtAllIsLevelOne() {
        assertThat(BehaviourMapper.level(new BigDecimal("0.01"), new BigDecimal("1000"))).isEqualTo(1);
        assertThat(BehaviourMapper.level(ZERO, ZERO)).isEqualTo(1);
    }

    @Test
    void yearsAreListedNewestFirstWithTheirDaysInOrder() {
        BehaviourReport report = new BehaviourReport(Currency.getInstance("COP"), List.of(),
                Money.of("0", "COP"), Money.of("0", "COP"), List.of(
                        new DailySpend(LocalDate.of(2024, 12, 30), Money.of("100", "COP")),
                        new DailySpend(LocalDate.of(2025, 1, 2), Money.of("300", "COP")),
                        new DailySpend(LocalDate.of(2025, 1, 5), Money.of("150", "COP"))));
        BehaviourMapper mapper = new BehaviourMapper(new Messages(SupportedLanguage.ENGLISH),
                new DisplayFormats(Locale.US));

        BehaviourVm vm = mapper.map(report);

        assertThat(vm.years()).extracting(YearVm::year).containsExactly(2025, 2024);
        assertThat(vm.years().get(0).cells()).extracting(HeatCellVm::date)
                .containsExactly(LocalDate.of(2025, 1, 2), LocalDate.of(2025, 1, 5));
        assertThat(vm.years().get(0).cells().get(0).level()).isEqualTo(4);
    }
}
