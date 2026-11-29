package io.github.gerarc.arqueo.application.tax.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.tax.exception.MissingTaxParametersException;
import io.github.gerarc.arqueo.domain.tax.model.Depuration;
import io.github.gerarc.arqueo.domain.tax.model.ParameterStatus;
import io.github.gerarc.arqueo.domain.tax.model.SimulationLine;
import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameter;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxSimulation;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Income, depuration and tax with fake parameters (UVT = 100) and figures that are easy to check by hand. */
class TaxSimulationTest {

    private static final Currency COP = Currency.getInstance("COP");

    private static TaxParameters parameters(List<TaxBracket> brackets) {
        Map<TaxParameterKey, TaxParameter> values = new EnumMap<>(TaxParameterKey.class);
        put(values, TaxParameterKey.UVT, 100, ParameterStatus.CONFIRMED);
        put(values, TaxParameterKey.EXEMPT_LABOR_PERCENT, 25, ParameterStatus.CONFIRMED);
        put(values, TaxParameterKey.EXEMPT_LABOR_CAP_UVT, 790, ParameterStatus.CONFIRMED);
        put(values, TaxParameterKey.GLOBAL_CAP_PERCENT, 40, ParameterStatus.CONFIRMED);
        put(values, TaxParameterKey.GLOBAL_CAP_UVT, 1340, ParameterStatus.CONFIRMED);
        put(values, TaxParameterKey.DEPENDENT_387_PERCENT, 10, ParameterStatus.CONFIRMED);
        put(values, TaxParameterKey.DEPENDENT_387_MONTHLY_UVT, 32, ParameterStatus.CONFIRMED);
        put(values, TaxParameterKey.DEPENDENT_EXTRA_UVT, 72, ParameterStatus.CONFIRMED);
        put(values, TaxParameterKey.DEPENDENT_EXTRA_MAX, 4, ParameterStatus.CONFIRMED);
        put(values, TaxParameterKey.HOUSING_INTEREST_ANNUAL_UVT, 1200, ParameterStatus.UNCONFIRMED);
        return new TaxParameters(2030, values, brackets, Map.of());
    }

    private static void put(Map<TaxParameterKey, TaxParameter> values, TaxParameterKey key, long value,
            ParameterStatus status) {
        values.put(key, TaxParameter.of(BigDecimal.valueOf(value), status));
    }

    private static TaxEntry entry(TaxEntryBlock block, long pesos) {
        return new TaxEntry(UUID.randomUUID(), 2030, block, "c", new Money(BigDecimal.valueOf(pesos), COP), "r");
    }

    private static FlowRow row(long amount, TransactionType type) {
        return new FlowRow(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2030, 6, 1),
                new Money(BigDecimal.valueOf(amount), COP), type, false, "x");
    }

    private static TaxIncomeReport income(long laborWithholding, long dividends) {
        BigDecimal z = BigDecimal.ZERO;
        return new TaxIncomeReport(2030, z, z, z, z, BigDecimal.valueOf(laborWithholding), z, z, z, z, z,
                BigDecimal.valueOf(dividends), z, z, List.of());
    }

    private static BigDecimal line(List<SimulationLine> lines, String code) {
        return lines.stream().filter(l -> l.code().equals(code)).findFirst().orElseThrow().pesos();
    }

    @Test
    void incomeSplitsWhatTheStatementsShowFromWhatTheUserEntered() {
        List<FlowRow> rows = List.of(row(1000, TransactionType.INTEREST), row(-70, TransactionType.WITHHOLDING_TAX),
                row(-40, TransactionType.FINANCIAL_TRANSACTION_TAX), row(-5, TransactionType.UNCLASSIFIED));

        TaxIncomeReport report = IncomeCalculator.calculate(2030,
                List.of(entry(TaxEntryBlock.LABOR_INCOME, 5000), entry(TaxEntryBlock.LABOR_WITHHOLDING, 30)),
                Map.of(COP, rows), parameters(List.of()));

        assertThat(report.interestFromStatements()).isEqualByComparingTo("1000");
        assertThat(report.withholdingFromStatements()).isEqualByComparingTo("70");
        assertThat(report.gmfPaid()).isEqualByComparingTo("40");
        assertThat(report.laborGross()).isEqualByComparingTo("5000");
        assertThat(report.totalWithholdings()).isEqualByComparingTo("100");
        assertThat(report.warnings()).extracting("code").contains("tax.movements.unclassified");
    }

    @Test
    void depurationAppliesEachLimitAndTheGlobalCapAndOnlyAsksForTheParametersItUses() {
        // gross 10,000,000; mandatory 400,000 + 400,000 -> net 9,200,000. One dependent, housing interest 200,000.
        // 387: min(10% of gross, 32 UVT x 12 = 38,400) = 38,400. Housing: min(200,000, 1,200 UVT = 120,000) = 120,000.
        // Labor 25 %: (9,200,000 - 158,400) x 25 % is far above 790 UVT = 79,000, so 79,000.
        // Limited total 237,400 against the cap min(40 % of 9,200,000, 1,340 UVT = 134,000) = 134,000.
        // Outside the cap: extra dependent 72 UVT = 7,200. Taxable = 9,200,000 - 134,000 - 7,200 = 9,058,800.
        BigDecimal z = BigDecimal.ZERO;
        TaxIncomeReport income = new TaxIncomeReport(2030, BigDecimal.valueOf(10_000_000), BigDecimal.valueOf(400_000),
                BigDecimal.valueOf(400_000), z, z, z, z, z, z, z, z, z, z, List.of());

        Depuration depuration = DepurationCalculator.calculate(2030, income,
                List.of(entry(TaxEntryBlock.DEPENDENT, 0), entry(TaxEntryBlock.HOUSING_INTEREST, 200_000)),
                parameters(List.of()));

        assertThat(line(depuration.lines(), "ded.dependents387")).isEqualByComparingTo("38400");
        assertThat(line(depuration.lines(), "ded.housing")).isEqualByComparingTo("120000");
        assertThat(line(depuration.lines(), "ex.labor25")).isEqualByComparingTo("79000");
        assertThat(line(depuration.lines(), "limited.total")).isEqualByComparingTo("237400");
        assertThat(line(depuration.lines(), "limited.allowed")).isEqualByComparingTo("134000");
        assertThat(line(depuration.lines(), "ded.dependentsExtra")).isEqualByComparingTo("7200");
        assertThat(depuration.taxableGeneral()).isEqualByComparingTo("9058800");
        assertThat(depuration.warnings()).extracting("code").containsExactly("tax.parameter.unconfirmed");
    }

    @Test
    void taxUsesTheMarginalRatesOfTheTableAndSubtractsWithholdings() {
        // table in UVT: from 0 at 0 %, from 100 at 10 %, from 200 at 20 %. Base 25,000 pesos = 250 UVT:
        // (200 - 100) x 10 % + (250 - 200) x 20 % = 20 UVT = 2,000 pesos. Withholdings 500 -> balance 1,500.
        TaxParameters params = parameters(List.of(new TaxBracket(BigDecimal.ZERO, BigDecimal.ZERO),
                new TaxBracket(BigDecimal.valueOf(100), BigDecimal.TEN),
                new TaxBracket(BigDecimal.valueOf(200), BigDecimal.valueOf(20))));
        Depuration depuration = new Depuration(2030, List.of(), BigDecimal.valueOf(25_000), List.of());

        TaxSimulation simulation = TaxCalculator.calculate(depuration, income(500, 0), params);

        assertThat(simulation.generalTax()).isEqualByComparingTo("2000");
        assertThat(simulation.balance()).isEqualByComparingTo("1500");
        assertThat(simulation.warnings()).extracting("code").contains("tax.simulation.notOfficial");
    }

    @Test
    void anOverpaidYearGivesANegativeBalanceAndATableIsNeededOnlyWhenThereIsTaxableIncome() {
        TaxSimulation none = TaxCalculator.calculate(new Depuration(2030, List.of(), BigDecimal.ZERO, List.of()),
                income(800, 0), parameters(List.of()));
        assertThat(none.totalDue()).isEqualByComparingTo("0");
        assertThat(none.balance()).isEqualByComparingTo("-800");

        assertThatThrownBy(() -> TaxCalculator.calculate(
                new Depuration(2030, List.of(), BigDecimal.valueOf(1000), List.of()), income(0, 0),
                parameters(List.of()))).isInstanceOf(MissingTaxParametersException.class);
    }
}
