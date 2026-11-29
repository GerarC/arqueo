package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.tax.model.SimulationLine;
import io.github.gerarc.arqueo.domain.tax.model.Depuration;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Depuration of the general cédula for an employee: labor income net of the mandatory contributions, plus capital
 * income net of the inflationary component; then the exempt income and deductions, each with its own limit, the
 * 25 % exempt labor income, the global cap (the smaller of 40 % of the net income and 1.340 UVT), and the items
 * outside the cap (extra dependents, 1 % of purchases). A parameter is only required when its item has a value.
 * Pure. Every amount is in pesos, rounded to whole pesos in the lines.
 */
public final class DepurationCalculator {

    private DepurationCalculator() {
    }

    public static Depuration calculate(int year, TaxIncomeReport income, List<TaxEntry> entries,
            TaxParameters parameters) {
        ParameterReader read = new ParameterReader(parameters);
        List<SimulationLine> lines = new ArrayList<>();
        Set<String> missingTrm = new LinkedHashSet<>();
        BigDecimal months = BigDecimal.valueOf(12);

        // labor
        BigDecimal gross = income.laborGross();
        BigDecimal incrngo = income.mandatoryHealth().add(income.mandatoryPension());
        BigDecimal laborNet = gross.subtract(incrngo).max(BigDecimal.ZERO);
        add(lines, "labor.gross", gross, 32);
        add(lines, "labor.incrngo", incrngo, null);
        add(lines, "labor.net", laborNet, null);

        // capital
        BigDecimal interest = income.interestFromStatements();
        BigDecimal inflationary = interest.signum() > 0
                ? interest.multiply(read.fraction(TaxParameterKey.INFLATIONARY_COMPONENT_PERCENT)) : BigDecimal.ZERO;
        BigDecimal capitalNet = interest.add(income.capitalManual()).subtract(inflationary).max(BigDecimal.ZERO);
        add(lines, "capital.interest", interest, 58);
        add(lines, "capital.manual", income.capitalManual(), 58);
        add(lines, "capital.inflationary", inflationary, null);
        add(lines, "capital.net", capitalNet, null);
        BigDecimal netIncome = laborNet.add(capitalNet);
        add(lines, "net.general", netIncome, null);

        // deductions and exempt income with their own limits
        int dependents = (int) entries.stream().filter(e -> e.block() == TaxEntryBlock.DEPENDENT).count();
        BigDecimal dependents387 = BigDecimal.ZERO;
        if (dependents > 0 && gross.signum() > 0) {
            BigDecimal tenPercent = gross.multiply(read.fraction(TaxParameterKey.DEPENDENT_387_PERCENT));
            BigDecimal cap = read.pesos(TaxParameterKey.DEPENDENT_387_MONTHLY_UVT).multiply(months);
            dependents387 = tenPercent.min(cap);
        }
        BigDecimal housing = limited(IncomeCalculator.entries(entries, TaxEntryBlock.HOUSING_INTEREST, parameters,
                missingTrm), read, TaxParameterKey.HOUSING_INTEREST_ANNUAL_UVT, BigDecimal.ONE);
        BigDecimal health = limited(IncomeCalculator.entries(entries, TaxEntryBlock.PREPAID_HEALTH, parameters,
                missingTrm), read, TaxParameterKey.PREPAID_HEALTH_MONTHLY_UVT, months);
        BigDecimal icetex = limited(IncomeCalculator.entries(entries, TaxEntryBlock.ICETEX_INTEREST, parameters,
                missingTrm), read, TaxParameterKey.ICETEX_INTEREST_UVT, BigDecimal.ONE);
        BigDecimal gmf = income.gmfPaid().signum() > 0
                ? income.gmfPaid().multiply(read.fraction(TaxParameterKey.GMF_DEDUCTIBLE_PERCENT)) : BigDecimal.ZERO;
        BigDecimal voluntary = BigDecimal.ZERO;
        if (income.voluntaryPensionAfc().signum() > 0) {
            BigDecimal byPercent = gross.multiply(read.fraction(TaxParameterKey.VOLUNTARY_PENSION_PERCENT));
            voluntary = income.voluntaryPensionAfc()
                    .min(byPercent.min(read.pesos(TaxParameterKey.VOLUNTARY_PENSION_CAP_UVT)));
        }
        add(lines, "ded.dependents387", dependents387, null);
        add(lines, "ded.housing", housing, null);
        add(lines, "ded.prepaidHealth", health, null);
        add(lines, "ded.icetex", icetex, null);
        add(lines, "ded.gmf", gmf, null);
        add(lines, "ex.voluntary", voluntary, null);

        BigDecimal beforeLabor25 = dependents387.add(housing).add(health).add(icetex).add(gmf).add(voluntary);
        BigDecimal exemptLabor = BigDecimal.ZERO;
        if (laborNet.signum() > 0) {
            BigDecimal base = laborNet.subtract(beforeLabor25).max(BigDecimal.ZERO);
            exemptLabor = base.multiply(read.fraction(TaxParameterKey.EXEMPT_LABOR_PERCENT))
                    .min(read.pesos(TaxParameterKey.EXEMPT_LABOR_CAP_UVT));
        }
        add(lines, "ex.labor25", exemptLabor, null);

        BigDecimal limitedTotal = beforeLabor25.add(exemptLabor);
        BigDecimal allowed = BigDecimal.ZERO;
        if (limitedTotal.signum() > 0) {
            BigDecimal cap = netIncome.multiply(read.fraction(TaxParameterKey.GLOBAL_CAP_PERCENT))
                    .min(read.pesos(TaxParameterKey.GLOBAL_CAP_UVT));
            allowed = limitedTotal.min(cap);
            add(lines, "limited.cap", cap, null);
        }
        add(lines, "limited.total", limitedTotal, null);
        add(lines, "limited.allowed", allowed, 92);

        BigDecimal afterCap = netIncome.subtract(allowed).max(BigDecimal.ZERO);
        BigDecimal extraDependents = BigDecimal.ZERO;
        if (dependents > 0) {
            int counted = Math.min(dependents, read.value(TaxParameterKey.DEPENDENT_EXTRA_MAX).intValue());
            extraDependents = read.pesos(TaxParameterKey.DEPENDENT_EXTRA_UVT).multiply(BigDecimal.valueOf(counted))
                    .min(afterCap);
        }
        add(lines, "ded.dependentsExtra", extraDependents, 139);
        BigDecimal onePercent = limited(IncomeCalculator.entries(entries, TaxEntryBlock.ONE_PERCENT_PURCHASES,
                parameters, missingTrm), read, TaxParameterKey.PURCHASES_ONE_PERCENT_CAP_UVT, BigDecimal.ONE)
                .min(afterCap.subtract(extraDependents));
        add(lines, "ded.onePercent", onePercent, 28);

        BigDecimal taxable = afterCap.subtract(extraDependents).subtract(onePercent).max(BigDecimal.ZERO);
        add(lines, "taxable.general", taxable, 97);

        List<TaxWarning> warnings = new ArrayList<>(income.warnings());
        warnings.addAll(read.unconfirmedWarnings());
        return new Depuration(year, lines, taxable.setScale(0, RoundingMode.HALF_UP), warnings);
    }

    /** The amount, or its limit (in UVT times a multiplier) when the amount is larger; no limit is read for zero. */
    private static BigDecimal limited(BigDecimal amount, ParameterReader read, TaxParameterKey key,
            BigDecimal multiplier) {
        if (amount.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return amount.min(read.pesos(key).multiply(multiplier));
    }

    static void add(List<SimulationLine> lines, String code, BigDecimal pesos, Integer box) {
        lines.add(new SimulationLine(code, pesos.setScale(0, RoundingMode.HALF_UP), Optional.ofNullable(box)));
    }
}
