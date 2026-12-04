package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AccountScopeTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final UUID FIRST = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID SECOND = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final DateRange YEAR = new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));

    private static FlowRow expense(UUID account, String amount) {
        return new FlowRow(UUID.randomUUID(), account, LocalDate.of(2025, 3, 3),
                new Money(new BigDecimal(amount), COP), TransactionType.PURCHASE, false, "synthetic");
    }

    private final AnalyticsQueryPort queries = (currency, range) -> List.of(expense(FIRST, "-100"),
            expense(SECOND, "-40"));

    @Test
    void summaryOnlyCountsTheChosenAccounts() {
        GetSummaryReportUseCase useCase = new GetSummaryReportUseCase(queries);

        assertThat(useCase.getSummaryReport(new SummaryQuery(COP, YEAR, Set.of(FIRST))).totals().expense().amount())
                .isEqualByComparingTo("-100");
        assertThat(useCase.getSummaryReport(new SummaryQuery(COP, YEAR)).totals().expense().amount())
                .isEqualByComparingTo("-140");
    }

    @Test
    void behaviourOnlyCountsTheChosenAccounts() {
        GetBehaviourReportUseCase useCase = new GetBehaviourReportUseCase(queries);

        assertThat(useCase.getBehaviourReport(new SummaryQuery(COP, YEAR, Set.of(SECOND))).firstFortnight().amount())
                .isEqualByComparingTo("40");
    }
}
