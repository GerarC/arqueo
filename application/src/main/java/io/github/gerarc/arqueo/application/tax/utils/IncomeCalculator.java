package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Adds up the income and withholdings of a year. From the statements: interest and fund yields (movements typed
 * INTEREST that are positive), withholdings (WITHHOLDING_TAX) and the GMF paid (FINANCIAL_TRANSACTION_TAX). From
 * the manual entries: everything else. Foreign amounts use the TRM of 31 December. Pure.
 */
public final class IncomeCalculator {

    private IncomeCalculator() {
    }

    public static TaxIncomeReport calculate(int year, List<TaxEntry> entries, Map<Currency, List<FlowRow>> flows,
            TaxParameters parameters) {
        Set<String> missingTrm = new LinkedHashSet<>();
        List<FlowRow> rows = new ArrayList<>();
        flows.values().forEach(rows::addAll);

        BigDecimal interest = rows(rows, parameters, missingTrm,
                r -> r.type() == TransactionType.INTEREST && r.amount().amount().signum() > 0);
        BigDecimal withholding = rows(rows, parameters, missingTrm, r -> r.type() == TransactionType.WITHHOLDING_TAX);
        BigDecimal gmf = rows(rows, parameters, missingTrm,
                r -> r.type() == TransactionType.FINANCIAL_TRANSACTION_TAX);

        BigDecimal capitalManual = entries(entries, TaxEntryBlock.CAPITAL_INCOME, parameters, missingTrm);
        List<TaxWarning> warnings = new ArrayList<>();
        if (capitalManual.signum() > 0 && interest.signum() > 0) {
            warnings.add(TaxWarning.of("tax.income.manualAndStatementCapital"));
        }
        if (interest.signum() > 0) {
            warnings.add(TaxWarning.of("tax.income.fundYieldTreatment"));
        }
        TaxIncomeReport report = new TaxIncomeReport(year,
                entries(entries, TaxEntryBlock.LABOR_INCOME, parameters, missingTrm),
                entries(entries, TaxEntryBlock.MANDATORY_HEALTH, parameters, missingTrm),
                entries(entries, TaxEntryBlock.MANDATORY_PENSION, parameters, missingTrm),
                entries(entries, TaxEntryBlock.VOLUNTARY_PENSION_AFC, parameters, missingTrm),
                entries(entries, TaxEntryBlock.LABOR_WITHHOLDING, parameters, missingTrm),
                interest, capitalManual, withholding,
                entries(entries, TaxEntryBlock.CAPITAL_WITHHOLDING, parameters, missingTrm), gmf,
                entries(entries, TaxEntryBlock.DIVIDEND_INCOME, parameters, missingTrm),
                entries(entries, TaxEntryBlock.DIVIDEND_WITHHOLDING, parameters, missingTrm),
                entries(entries, TaxEntryBlock.OCCASIONAL_GAIN, parameters, missingTrm), warnings);
        for (String currency : missingTrm) {
            warnings.add(TaxWarning.of("tax.trm.missing", "currency", currency, "year", Integer.toString(year)));
        }
        long unclassified = rows.stream().filter(r -> r.type() == TransactionType.UNCLASSIFIED).count();
        if (unclassified > 0) {
            warnings.add(TaxWarning.of("tax.movements.unclassified", "count", Long.toString(unclassified)));
        }
        return new TaxIncomeReport(year, report.laborGross(), report.mandatoryHealth(), report.mandatoryPension(),
                report.voluntaryPensionAfc(), report.laborWithholding(), report.interestFromStatements(),
                report.capitalManual(), report.withholdingFromStatements(), report.capitalWithholdingManual(),
                report.gmfPaid(), report.dividends(), report.dividendWithholding(), report.occasionalGains(),
                warnings);
    }

    /** Sum of the absolute amounts (in pesos) of the rows that pass the filter. */
    private static BigDecimal rows(List<FlowRow> rows, TaxParameters parameters, Set<String> missingTrm,
            Predicate<FlowRow> filter) {
        BigDecimal total = BigDecimal.ZERO;
        for (FlowRow row : rows) {
            if (!filter.test(row)) {
                continue;
            }
            Optional<BigDecimal> pesos = Pesos.of(row.amount(), parameters);
            if (pesos.isPresent()) {
                total = total.add(pesos.get().abs());
            } else {
                missingTrm.add(row.amount().currency().getCurrencyCode());
            }
        }
        return total;
    }

    static BigDecimal entries(List<TaxEntry> entries, TaxEntryBlock block, TaxParameters parameters,
            Set<String> missingTrm) {
        BigDecimal total = BigDecimal.ZERO;
        for (TaxEntry entry : entries) {
            if (entry.block() != block) {
                continue;
            }
            Optional<BigDecimal> pesos = Pesos.of(entry.amount(), parameters);
            if (pesos.isPresent()) {
                total = total.add(pesos.get());
            } else {
                missingTrm.add(entry.amount().currency().getCurrencyCode());
            }
        }
        return total;
    }
}
