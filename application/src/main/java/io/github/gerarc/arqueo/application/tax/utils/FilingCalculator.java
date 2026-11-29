package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.application.analytics.utils.FlowClassifier;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.FilingConditionKind;
import io.github.gerarc.arqueo.domain.tax.model.FilingConditionResult;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Evaluates the conditions of art. 592 ET (ADR 0009). Every figure is a lower bound: it only sees what the
 * statements show. Foreign flows are converted at the TRM of 31 December. Pure.
 *
 * <ul>
 *   <li>Equity: the gross assets at 31 December (debts do not reduce it), more than the threshold.
 *   <li>Income: income movements (internal transfers and investment moves excluded), at least the threshold.
 *   <li>Card consumption: purchases on credit cards, without fees, interest or payments.
 *   <li>Purchases: every outflow that is an expense, by any means, without taxes, fees and interest.
 *   <li>Deposits: every inflow into a non-card account, internal transfers included (they are deposits).
 * </ul>
 */
public final class FilingCalculator {

    private static final Set<TransactionType> NOT_A_PURCHASE = EnumSet.of(TransactionType.WITHHOLDING_TAX,
            TransactionType.FINANCIAL_TRANSACTION_TAX, TransactionType.MANAGEMENT_FEE, TransactionType.COMMISSION,
            TransactionType.CARD_INTEREST);
    private static final Set<TransactionType> NOT_A_CARD_PURCHASE = EnumSet.of(TransactionType.CARD_PAYMENT,
            TransactionType.INTERNAL_TRANSFER);

    private FilingCalculator() {
    }

    public static FilingObligationReport calculate(int year, boolean vatResponsible, EquityReport equity,
            Map<Currency, List<FlowRow>> flows, Map<UUID, AccountKind> kinds, TaxParameters parameters) {
        List<TaxWarning> warnings = new ArrayList<>(equity.warnings());
        Set<String> missingTrm = new LinkedHashSet<>();
        boolean[] converted = {false};
        List<FlowRow> all = new ArrayList<>();
        flows.values().forEach(all::addAll);

        BigDecimal income = sum(all, parameters, missingTrm, converted,
                r -> FlowClassifier.classify(r) == FlowKind.INCOME && r.amount().amount().signum() > 0);
        BigDecimal card = sum(all, parameters, missingTrm, converted,
                r -> kinds.get(r.accountId()) == AccountKind.CREDIT_CARD && r.amount().amount().signum() < 0
                        && !r.inInternalTransfer() && !NOT_A_CARD_PURCHASE.contains(r.type())
                        && !NOT_A_PURCHASE.contains(r.type()));
        BigDecimal purchases = sum(all, parameters, missingTrm, converted,
                r -> FlowClassifier.classify(r) == FlowKind.EXPENSE && r.amount().amount().signum() < 0
                        && !NOT_A_PURCHASE.contains(r.type()));
        BigDecimal deposits = sum(all, parameters, missingTrm, converted,
                r -> kinds.get(r.accountId()) != AccountKind.CREDIT_CARD && r.amount().amount().signum() > 0);

        List<FilingConditionResult> conditions = new ArrayList<>();
        conditions.add(condition(FilingConditionKind.EQUITY, equity.grossEquity(),
                TaxParameterKey.PATRIMONIO_THRESHOLD_UVT, true, parameters));
        conditions.add(condition(FilingConditionKind.INCOME, income, TaxParameterKey.INCOME_THRESHOLD_UVT, false,
                parameters));
        conditions.add(condition(FilingConditionKind.CARD_CONSUMPTION, card, TaxParameterKey.CARD_THRESHOLD_UVT,
                true, parameters));
        conditions.add(condition(FilingConditionKind.PURCHASES, purchases, TaxParameterKey.PURCHASES_THRESHOLD_UVT,
                true, parameters));
        conditions.add(condition(FilingConditionKind.DEPOSITS, deposits, TaxParameterKey.DEPOSITS_THRESHOLD_UVT,
                true, parameters));
        conditions.add(new FilingConditionResult(FilingConditionKind.VAT_RESPONSIBLE, Optional.empty(),
                Optional.empty(), Optional.empty(), vatResponsible));

        for (String currency : missingTrm) {
            if (warnings.stream().noneMatch(w -> w.code().equals("tax.trm.missing")
                    && currency.equals(w.params().get("currency")))) {
                warnings.add(TaxWarning.of("tax.trm.missing", "currency", currency, "year", Integer.toString(year)));
            }
        }
        if (converted[0]) {
            warnings.add(TaxWarning.of("tax.flows.convertedAtYearEndTrm"));
        }
        long unclassified = all.stream().filter(r -> r.type() == TransactionType.UNCLASSIFIED).count();
        if (unclassified > 0) {
            warnings.add(TaxWarning.of("tax.movements.unclassified", "count", Long.toString(unclassified)));
        }
        warnings.add(TaxWarning.of("tax.flows.lowerBound"));
        boolean obligated = conditions.stream().anyMatch(FilingConditionResult::met);
        return new FilingObligationReport(year, conditions, obligated, warnings);
    }

    private static BigDecimal sum(List<FlowRow> rows, TaxParameters parameters, Set<String> missingTrm,
            boolean[] converted, Predicate<FlowRow> filter) {
        BigDecimal total = BigDecimal.ZERO;
        for (FlowRow row : rows) {
            if (!filter.test(row)) {
                continue;
            }
            Optional<BigDecimal> pesos = Pesos.of(row.amount(), parameters);
            if (pesos.isEmpty()) {
                missingTrm.add(row.amount().currency().getCurrencyCode());
                continue;
            }
            if (!row.amount().currency().equals(Pesos.COP)) {
                converted[0] = true;
            }
            total = total.add(pesos.get().abs());
        }
        return total;
    }

    private static FilingConditionResult condition(FilingConditionKind kind, BigDecimal value,
            TaxParameterKey thresholdKey, boolean strictlyMore, TaxParameters parameters) {
        BigDecimal thresholdUvt = parameters.require(thresholdKey);
        BigDecimal thresholdPesos = parameters.pesos(thresholdUvt);
        int comparison = value.compareTo(thresholdPesos);
        boolean met = strictlyMore ? comparison > 0 : comparison >= 0;
        return new FilingConditionResult(kind, Optional.of(value), Optional.of(thresholdUvt),
                Optional.of(thresholdPesos), met);
    }
}
