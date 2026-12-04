package io.github.gerarc.arqueo.application.profile.utils.constants;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.Set;

/** Constants of {@link ProfileCalculator}. */
public final class ProfileCalculatorConstants {

    private ProfileCalculatorConstants() {
    }

    /** The movement types that are the cost of having and using financial products. */
    public static final Set<TransactionType> COST_TYPES = Set.of(TransactionType.WITHHOLDING_TAX,
            TransactionType.FINANCIAL_TRANSACTION_TAX, TransactionType.MANAGEMENT_FEE, TransactionType.COMMISSION,
            TransactionType.CARD_INTEREST);

    public static final int FRACTION_SCALE = 4;
}
