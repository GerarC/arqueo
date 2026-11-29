package io.github.gerarc.arqueo.application.tax.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.tax.exception.MissingTaxParametersException;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.FilingConditionKind;
import io.github.gerarc.arqueo.domain.tax.model.FilingConditionResult;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationReport;
import io.github.gerarc.arqueo.domain.tax.model.ParameterStatus;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameter;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Equity and filing-obligation calculations with synthetic accounts and fake parameters (UVT = 100). */
class TaxCalculationsTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final Currency USD = Currency.getInstance("USD");
    private static final String SHA = "a".repeat(64);
    private static final Account SAVINGS = Account.identify(new Institution("bank"), AccountKind.SAVINGS, "1111");
    private static final Account OTHER_SAVINGS = Account.identify(new Institution("bank"), AccountKind.SAVINGS, "2222");
    private static final Account CARD = Account.identifyByLast4(new Institution("bank"), AccountKind.CREDIT_CARD, "3333");

    private static TaxParameters parameters(Map<Currency, BigDecimal> trm) {
        Map<TaxParameterKey, TaxParameter> values = new EnumMap<>(TaxParameterKey.class);
        values.put(TaxParameterKey.UVT, TaxParameter.of(BigDecimal.valueOf(100), ParameterStatus.CONFIRMED));
        for (TaxParameterKey key : List.of(TaxParameterKey.PATRIMONIO_THRESHOLD_UVT, TaxParameterKey.INCOME_THRESHOLD_UVT,
                TaxParameterKey.CARD_THRESHOLD_UVT, TaxParameterKey.PURCHASES_THRESHOLD_UVT,
                TaxParameterKey.DEPOSITS_THRESHOLD_UVT)) {
            values.put(key, TaxParameter.of(BigDecimal.valueOf(1000), ParameterStatus.CONFIRMED));
        }
        return new TaxParameters(2030, values, List.of(), trm);
    }

    private static StatementOverview statement(Account account, Currency currency, LocalDate from, LocalDate to,
            long closing) {
        return new StatementOverview(UUID.randomUUID(), UUID.randomUUID(), SHA, "parser", account,
                new StatementPeriod(from, to), Optional.empty(),
                new SourcedMoney(new Money(BigDecimal.valueOf(closing), currency), new SourceRef(SHA, 1, 1)),
                ReconciliationStatus.RECONCILED);
    }

    private static FlowRow row(Account account, long amount, TransactionType type, boolean transfer) {
        return new FlowRow(UUID.randomUUID(), uuid(account), LocalDate.of(2030, 5, 5),
                new Money(BigDecimal.valueOf(amount), COP), type, transfer, "x");
    }

    private static UUID uuid(Account account) {
        return io.github.gerarc.arqueo.domain.shared.utils.FactIds.account(account);
    }

    @Test
    void equityListsAssetsAndCardDebtsAndWarnsWhenTheBalanceIsNotAtYearEnd() {
        LocalDate dec31 = LocalDate.of(2030, 12, 31);
        List<StatementOverview> overviews = List.of(
                statement(SAVINGS, COP, LocalDate.of(2030, 12, 1), dec31, 500),
                statement(OTHER_SAVINGS, COP, LocalDate.of(2030, 11, 1), LocalDate.of(2030, 11, 30), 200),
                statement(CARD, COP, LocalDate.of(2030, 12, 1), dec31, -70));

        EquityReport report = EquityCalculator.calculate(2030, overviews, List.of(), parameters(Map.of()));

        assertThat(report.grossEquity()).isEqualByComparingTo("700");
        assertThat(report.debtsTotal()).isEqualByComparingTo("70");
        assertThat(report.netEquity()).isEqualByComparingTo("630");
        assertThat(report.warnings()).extracting("code").containsExactly("tax.equity.notAtYearEnd");
    }

    @Test
    void equityLeavesOutForeignAmountsWithoutTrmAndConvertsThemWithIt() {
        List<StatementOverview> overviews = List.of(statement(SAVINGS, USD, LocalDate.of(2030, 12, 1),
                LocalDate.of(2030, 12, 31), 10));
        TaxEntry house = new TaxEntry(UUID.randomUUID(), 2030, TaxEntryBlock.ASSET, "house",
                new Money(BigDecimal.valueOf(1000), COP), "deed");

        EquityReport without = EquityCalculator.calculate(2030, overviews, List.of(house), parameters(Map.of()));
        EquityReport with = EquityCalculator.calculate(2030, overviews, List.of(house),
                parameters(Map.of(USD, BigDecimal.valueOf(4))));

        assertThat(without.grossEquity()).isEqualByComparingTo("1000");
        assertThat(without.warnings()).extracting("code").containsExactly("tax.trm.missing");
        assertThat(with.grossEquity()).isEqualByComparingTo("1040");
        assertThat(with.warnings()).isEmpty();
    }

    @Test
    void filingCountsInternalTransfersAsDepositsButNotAsIncomeOrPurchases() {
        EquityReport equity = EquityCalculator.calculate(2030, List.of(), List.of(), parameters(Map.of()));
        UUID savings = uuid(SAVINGS);
        List<FlowRow> rows = List.of(
                row(SAVINGS, 150_000, TransactionType.PAYROLL_INCOME, false),
                row(SAVINGS, 50_000, TransactionType.INTERNAL_TRANSFER, true),
                row(SAVINGS, -20_000, TransactionType.PURCHASE, false),
                row(SAVINGS, -50_000, TransactionType.INTERNAL_TRANSFER, true),
                row(CARD, -30_000, TransactionType.PURCHASE, false),
                row(CARD, -5_000, TransactionType.CARD_INTEREST, false));
        Map<UUID, AccountKind> kinds = Map.of(savings, AccountKind.SAVINGS, uuid(CARD), AccountKind.CREDIT_CARD);

        FilingObligationReport report = FilingCalculator.calculate(2030, false, equity, Map.of(COP, rows), kinds,
                parameters(Map.of()));

        assertThat(value(report, FilingConditionKind.INCOME)).isEqualByComparingTo("150000");
        assertThat(value(report, FilingConditionKind.DEPOSITS)).isEqualByComparingTo("200000");
        assertThat(value(report, FilingConditionKind.PURCHASES)).isEqualByComparingTo("50000");
        assertThat(value(report, FilingConditionKind.CARD_CONSUMPTION)).isEqualByComparingTo("30000");
        // thresholds are 1000 UVT x 100 = 100,000 pesos: income (>=) and deposits (>) are met, purchases are not
        assertThat(report.conditions()).filteredOn(FilingConditionResult::met).extracting("kind")
                .containsExactly(FilingConditionKind.INCOME, FilingConditionKind.DEPOSITS);
        assertThat(report.obligated()).isTrue();
        assertThat(report.warnings()).extracting("code").contains("tax.flows.lowerBound");
    }

    @Test
    void filingFailsNamingTheEmptyParameter() {
        EquityReport equity = EquityCalculator.calculate(2030, List.of(), List.of(), TaxParameters.blank(2030));

        assertThatThrownBy(() -> FilingCalculator.calculate(2030, false, equity, Map.of(), Map.of(),
                TaxParameters.blank(2030)))
                .isInstanceOf(MissingTaxParametersException.class)
                .satisfies(e -> assertThat(((MissingTaxParametersException) e).params())
                        .containsEntry("parameter", "patrimonio.threshold.uvt"));
    }

    @Test
    void vatResponsibleAloneMakesThePersonFile() {
        EquityReport equity = EquityCalculator.calculate(2030, List.of(), List.of(), parameters(Map.of()));

        FilingObligationReport report = FilingCalculator.calculate(2030, true, equity, Map.of(), Map.of(),
                parameters(Map.of()));

        assertThat(report.obligated()).isTrue();
    }

    private static BigDecimal value(FilingObligationReport report, FilingConditionKind kind) {
        return report.conditions().stream().filter(c -> c.kind() == kind).findFirst().orElseThrow().value()
                .orElseThrow();
    }
}
