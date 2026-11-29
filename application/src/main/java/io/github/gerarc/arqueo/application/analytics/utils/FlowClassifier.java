package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;

/** Decides the {@link FlowKind} of a movement. Pure. */
public final class FlowClassifier {

    private FlowClassifier() {
    }

    public static FlowKind classify(FlowRow row) {
        if (row.inInternalTransfer()) {
            return FlowKind.INTERNAL;
        }
        return switch (row.type()) {
            case INTERNAL_TRANSFER, CARD_PAYMENT -> FlowKind.INTERNAL;
            case FUND_DEPOSIT, FUND_WITHDRAWAL -> FlowKind.INVESTMENT;
            case PAYROLL_INCOME -> FlowKind.INCOME;
            case WITHHOLDING_TAX, FINANCIAL_TRANSACTION_TAX, MANAGEMENT_FEE, COMMISSION, CARD_INTEREST ->
                    FlowKind.EXPENSE;
            // INTEREST and everything else follow the sign; a zero amount counts as an expense (adds nothing).
            default -> row.amount().signum() > 0 ? FlowKind.INCOME : FlowKind.EXPENSE;
        };
    }
}
