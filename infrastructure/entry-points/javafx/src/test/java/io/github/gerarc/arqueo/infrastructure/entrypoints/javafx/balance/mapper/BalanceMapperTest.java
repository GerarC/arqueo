package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.mapper;

import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import io.github.gerarc.arqueo.domain.movement.model.BalancePoint;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.viewmodel.BalanceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented balances and an invented account label: every amount here is made up. */
class BalanceMapperTest {

    private static final Messages MESSAGES = new Messages(SupportedLanguage.ENGLISH);
    private static final DisplayFormats FORMATS = new DisplayFormats(Locale.US);
    private static final BalanceMapper MAPPER = new BalanceMapper(MESSAGES, FORMATS);
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-4000-8000-000000000701");
    private static final String LABEL = "Synthetic account";
    private static final Currency COP = Currency.getInstance("COP");
    private static final Currency USD = Currency.getInstance("USD");

    /** A history in one currency with one point per day, the balances given in order. */
    private static BalanceHistory history(Currency currency, String... balances) {
        List<BalancePoint> points = new java.util.ArrayList<>();
        for (int i = 0; i < balances.length; i++) {
            LocalDate date = LocalDate.of(2026, 5, 1 + i);
            points.add(new BalancePoint(date, Money.of(balances[i], currency.getCurrencyCode()),
                    new SourceRef("f".repeat(64), 1, i + 1)));
        }
        return new BalanceHistory(ACCOUNT, currency, points);
    }

    @Test
    void anAccountWithOneCurrencyKeepsThePlainSeriesName() {
        List<BalanceVm> charts = MAPPER.mapAll(LABEL, List.of(history(COP, "100.00", "70.00")));

        assertThat(charts).singleElement().satisfies(chart -> {
            assertThat(chart.seriesName()).isEqualTo(LABEL);
            assertThat(chart.currency()).isEqualTo("COP");
            assertThat(chart.points()).hasSize(2);
        });
    }

    @Test
    void anAccountWithSeveralCurrenciesGivesOneChartPerCurrencyNamedWithItsCode() {
        List<BalanceVm> charts = MAPPER.mapAll(LABEL, List.of(
                history(COP, "100.00", "70.00"),
                history(USD, "50.00", "45.00", "45.00")));

        assertThat(charts).extracting(BalanceVm::seriesName).containsExactly(
                MESSAGES.get("account.ledger.title", LABEL, "COP"),
                MESSAGES.get("account.ledger.title", LABEL, "USD"));
        assertThat(charts).extracting(BalanceVm::currency).containsExactly("COP", "USD");
        assertThat(charts.get(1).points()).hasSize(3);
    }

    @Test
    void theMinimumAndMaximumOfEachChartComeOnlyFromItsOwnCurrency() {
        List<BalanceVm> charts = MAPPER.mapAll(LABEL, List.of(
                history(COP, "100.00", "70.00"),
                history(USD, "50.00", "45.00", "45.00")));

        BalanceVm pesos = charts.get(0);
        BalanceVm dollars = charts.get(1);
        assertThat(pesos.minText()).isEqualTo(FORMATS.money(Money.of("70.00", "COP")));
        assertThat(pesos.maxText()).isEqualTo(FORMATS.money(Money.of("100.00", "COP")));
        assertThat(dollars.minText()).isEqualTo(FORMATS.money(Money.of("45.00", "USD")));
        assertThat(dollars.maxText()).isEqualTo(FORMATS.money(Money.of("50.00", "USD")));
        assertThat(dollars.pointsText()).isEqualTo(MESSAGES.get("balance.points", "3"));
    }

    @Test
    void anAccountWithNoHistoryGivesOneEmptyChartNamedAfterTheAccount() {
        List<BalanceVm> charts = MAPPER.mapAll(LABEL, List.of());

        assertThat(charts).singleElement().satisfies(chart -> {
            assertThat(chart.seriesName()).isEqualTo(LABEL);
            assertThat(chart.currency()).isEmpty();
            assertThat(chart.empty()).isTrue();
        });
    }

    @Test
    void aCurrencyWithNoPointsIsAnEmptyChartThatKeepsItsCurrency() {
        BalanceVm chart = MAPPER.map(LABEL, new BalanceHistory(ACCOUNT, USD, List.of()));

        assertThat(chart.currency()).isEqualTo("USD");
        assertThat(chart.empty()).isTrue();
        assertThat(chart.minText()).isEmpty();
        assertThat(chart.maxText()).isEmpty();
    }
}
