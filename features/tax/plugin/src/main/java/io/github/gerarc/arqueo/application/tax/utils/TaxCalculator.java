package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.tax.exception.MissingTaxParametersException;
import io.github.gerarc.arqueo.domain.tax.model.*;

import io.github.gerarc.arqueo.domain.tax.model.Depuration;
import io.github.gerarc.arqueo.domain.tax.model.SimulationLine;
import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxSimulation;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.application.tax.utils.constants.TaxCalculatorConstants.HUNDRED;

/**
 * From the depuration to the balance: the taxable income plus the dividends (they join the base of the table, art.
 * 242), the tax by the marginal rates of the year's table, the dividend discount over its threshold, the flat tax on
 * occasional gains, and the withholdings. The advance for next year (art. 807) is not computed. Pure.
 */
public final class TaxCalculator {

    private TaxCalculator() {
    }

    public static TaxSimulation calculate(Depuration depuration, TaxIncomeReport income, TaxParameters parameters) {
        ParameterReader read = new ParameterReader(parameters);
        List<SimulationLine> lines = new ArrayList<>(depuration.lines());
        BigDecimal uvt = read.uvt();

        BigDecimal base = depuration.taxableGeneral().add(income.dividends());
        DepurationCalculator.add(lines, "dividends", income.dividends(), 104);
        DepurationCalculator.add(lines, "taxable.consolidated", base, 111);

        BigDecimal tax = BigDecimal.ZERO;
        if (base.signum() > 0) {
            tax = tableTax(base.divide(uvt, MathContext.DECIMAL64), parameters).multiply(uvt);
        }
        DepurationCalculator.add(lines, "tax.general", tax, null);

        BigDecimal discount = BigDecimal.ZERO;
        if (income.dividends().signum() > 0) {
            BigDecimal over = income.dividends().divide(uvt, MathContext.DECIMAL64)
                    .subtract(read.value(TaxParameterKey.DIVIDEND_THRESHOLD_UVT)).max(BigDecimal.ZERO);
            discount = over.multiply(read.fraction(TaxParameterKey.DIVIDEND_DISCOUNT_PERCENT)).multiply(uvt);
        }
        DepurationCalculator.add(lines, "discount.dividends", discount, null);
        BigDecimal net = tax.subtract(discount).max(BigDecimal.ZERO);
        DepurationCalculator.add(lines, "tax.net", net, 126);

        BigDecimal occasional = BigDecimal.ZERO;
        if (income.occasionalGains().signum() > 0) {
            occasional = income.occasionalGains().multiply(read.fraction(TaxParameterKey.OCCASIONAL_GAINS_PERCENT));
        }
        DepurationCalculator.add(lines, "tax.occasional", occasional, null);
        BigDecimal total = net.add(occasional);
        DepurationCalculator.add(lines, "tax.total", total, 129);
        BigDecimal withholdings = income.totalWithholdings();
        DepurationCalculator.add(lines, "withholdings", withholdings, 132);
        BigDecimal balance = total.subtract(withholdings);
        DepurationCalculator.add(lines, "balance", balance, null);

        List<TaxWarning> warnings = new ArrayList<>(depuration.warnings());
        for (TaxWarning warning : read.unconfirmedWarnings()) {
            if (!warnings.contains(warning)) {
                warnings.add(warning);
            }
        }
        if (base.signum() > 0) {
            warnings.add(TaxWarning.of("tax.simulation.tableCheck"));
        }
        warnings.add(TaxWarning.of("tax.simulation.notOfficial"));
        warnings.add(TaxWarning.of("tax.simulation.employeeOnly"));
        warnings.add(TaxWarning.of("tax.simulation.advanceNotComputed"));
        return new TaxSimulation(depuration.year(), lines, base.setScale(0, RoundingMode.HALF_UP),
                round(tax), round(discount), round(net), round(occasional), round(total), round(withholdings),
                round(balance), warnings);
    }

    /** Tax in UVT: each bracket taxes the part of the base that falls inside it at its marginal rate. */
    static BigDecimal tableTax(BigDecimal baseUvt, TaxParameters parameters) {
        List<TaxBracket> brackets = parameters.brackets();
        if (brackets.isEmpty()) {
            throw new MissingTaxParametersException(parameters.year(), "bracket");
        }
        BigDecimal tax = BigDecimal.ZERO;
        for (int i = 0; i < brackets.size(); i++) {
            BigDecimal from = brackets.get(i).fromUvt();
            if (baseUvt.compareTo(from) <= 0) {
                break;
            }
            BigDecimal to = i + 1 < brackets.size() ? baseUvt.min(brackets.get(i + 1).fromUvt()) : baseUvt;
            tax = tax.add(to.subtract(from).multiply(brackets.get(i).marginalPercent()).divide(HUNDRED,
                    MathContext.DECIMAL64));
        }
        return tax;
    }

    private static BigDecimal round(BigDecimal value) {
        return value.setScale(0, RoundingMode.HALF_UP);
    }
}
