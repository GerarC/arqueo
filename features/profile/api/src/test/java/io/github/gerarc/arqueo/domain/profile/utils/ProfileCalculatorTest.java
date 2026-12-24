package io.github.gerarc.arqueo.domain.profile.utils;

import io.github.gerarc.arqueo.domain.analytics.utils.SummaryCalculator;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProfileCalculatorTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final SummaryQuery QUERY = new SummaryQuery(COP,
            new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 31)));
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000007");
    private static final UUID GROCERIES = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

    private static FlowRow row(String date, String amount, TransactionType type, UUID category) {
        return new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.parse(date), Money.of(amount, "COP"), type, false,
                "synthetic", Optional.ofNullable(category));
    }

    private static StatementOverview statement(AccountKind kind, String number, String closing, LocalDate from,
            LocalDate to) {
        Account account = Account.identify(new Institution("example-bank"), kind, number);
        String sha = number + to;
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser", account,
                new StatementPeriod(from, to), Optional.empty(),
                new SourcedMoney(Money.of(closing, "COP"), new SourceRef(sha, 1, 2)), ReconciliationStatus.RECONCILED);
    }

    @Test
    void groupsSpendingByCategoryAndSeparatesFinancialCosts() {
        FinancialProfile profile = ProfileCalculator.calculate(QUERY, SummaryCalculator.calculate(QUERY, List.of(
                row("2025-01-05", "1000", TransactionType.PAYROLL_INCOME, null),
                row("2025-01-06", "-300", TransactionType.PURCHASE, GROCERIES),
                row("2025-01-07", "-100", TransactionType.PURCHASE, null),
                row("2025-02-01", "-50", TransactionType.MANAGEMENT_FEE, null),
                row("2025-02-02", "-50", TransactionType.CARD_PAYMENT, null))), List.of(
                row("2025-01-05", "1000", TransactionType.PAYROLL_INCOME, null),
                row("2025-01-06", "-300", TransactionType.PURCHASE, GROCERIES),
                row("2025-01-07", "-100", TransactionType.PURCHASE, null),
                row("2025-02-01", "-50", TransactionType.MANAGEMENT_FEE, null),
                row("2025-02-02", "-50", TransactionType.CARD_PAYMENT, null)), List.of());

        assertThat(profile.spendingByCategory()).hasSize(2);
        assertThat(profile.spendingByCategory().getFirst().categoryId()).contains(GROCERIES);
        assertThat(profile.spendingByCategory().getFirst().amount().amount()).isEqualByComparingTo("300");
        assertThat(profile.spendingByCategory().getFirst().share()).isEqualByComparingTo("0.6667");
        assertThat(profile.totalCosts().amount()).isEqualByComparingTo("50");
        assertThat(profile.costsShareOfIncome()).get().usingComparator(java.math.BigDecimal::compareTo)
                .isEqualTo(new java.math.BigDecimal("0.0500"));
        assertThat(profile.savingsRate()).get().usingComparator(java.math.BigDecimal::compareTo)
                .isEqualTo(new java.math.BigDecimal("0.5500"));
        assertThat(profile.averageMonthlySpend().amount()).isEqualByComparingTo("225");
    }

    @Test
    void noIncomeLeavesTheRatiosEmpty() {
        FinancialProfile profile = ProfileCalculator.calculate(QUERY, SummaryCalculator.calculate(QUERY, List.of(row("2025-01-06", "-300", TransactionType.PURCHASE, null))), List.of(row("2025-01-06", "-300", TransactionType.PURCHASE, null)), List.of());

        assertThat(profile.savingsRate()).isEmpty();
        assertThat(profile.costsShareOfIncome()).isEmpty();
        assertThat(profile.runwayMonths()).isEmpty();
        assertThat(profile.netWorth()).isEmpty();
    }

    @Test
    void netWorthCarriesBalancesForwardAndSplitsAssetsLiquidAndDebts() {
        List<StatementOverview> statements = List.of(
                statement(AccountKind.SAVINGS, "100011110001", "1000", LocalDate.of(2025, 1, 1),
                        LocalDate.of(2025, 1, 31)),
                statement(AccountKind.SAVINGS, "100011110001", "1500", LocalDate.of(2025, 2, 1),
                        LocalDate.of(2025, 2, 28)),
                statement(AccountKind.INVESTMENT_FUND, "100022220002", "400", LocalDate.of(2025, 1, 1),
                        LocalDate.of(2025, 1, 31)),
                statement(AccountKind.CREDIT_CARD, "100033330003", "-200", LocalDate.of(2025, 2, 1),
                        LocalDate.of(2025, 2, 28)));

        var points = NetWorthCalculator.calculate(QUERY, statements);

        assertThat(points).hasSize(3);
        assertThat(points.get(0).month()).isEqualTo(YearMonth.of(2025, 1));
        assertThat(points.get(0).netWorth().amount()).isEqualByComparingTo("1400");
        assertThat(points.get(2).assets().amount()).isEqualByComparingTo("1900");
        assertThat(points.get(2).liquid().amount()).isEqualByComparingTo("1500");
        assertThat(points.get(2).debts().amount()).isEqualByComparingTo("200");
        assertThat(points.get(2).netWorth().amount()).isEqualByComparingTo("1700");
    }
}
