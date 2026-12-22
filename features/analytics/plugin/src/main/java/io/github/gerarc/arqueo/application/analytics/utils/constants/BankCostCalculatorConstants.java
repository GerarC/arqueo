package io.github.gerarc.arqueo.application.analytics.utils.constants;

import io.github.gerarc.arqueo.domain.analytics.model.ChargeKey;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.Map;

public final class BankCostCalculatorConstants {

    private BankCostCalculatorConstants() {
    }

    /**
     * The movement types that are bank charges, with the figure (kind and detail) a statement would print them as.
     * Withholding is left out on purpose: the statements that have it print it.
     */
    public static final Map<TransactionType, ChargeKey> MOVEMENT_CHARGES = Map.of(
            TransactionType.MANAGEMENT_FEE, new ChargeKey(0, null, FactKind.FEE_CHARGED, "management"),
            TransactionType.COMMISSION, new ChargeKey(0, null, FactKind.FEE_CHARGED, "commission"),
            TransactionType.FINANCIAL_TRANSACTION_TAX,
            new ChargeKey(0, null, FactKind.TAX, "financial-transaction"));
}
