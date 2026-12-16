package io.github.gerarc.arqueo.application.tax.utils.constants;

import io.github.gerarc.arqueo.application.tax.utils.FilingCalculator;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.EnumSet;
import java.util.Set;

/** Constants of {@link FilingCalculator}. */
public final class FilingCalculatorConstants {

    private FilingCalculatorConstants() {
    }

    public static final Set<TransactionType> NOT_A_PURCHASE = EnumSet.of(TransactionType.WITHHOLDING_TAX,
            TransactionType.FINANCIAL_TRANSACTION_TAX, TransactionType.MANAGEMENT_FEE, TransactionType.COMMISSION,
            TransactionType.CARD_INTEREST);

    public static final Set<TransactionType> NOT_A_CARD_PURCHASE = EnumSet.of(TransactionType.CARD_PAYMENT,
            TransactionType.INTERNAL_TRANSFER);
}
