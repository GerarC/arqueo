package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.EnumSet;
import java.util.Set;

/** What income and spending are made of when a list has to add up to one of those figures. */
public final class CashFlowConstants {

    /** Every type but the ones that only move money between the user's own products (see {@code FlowRow}). */
    public static final Set<TransactionType> CASH_FLOW_TYPES = EnumSet.complementOf(EnumSet.of(
            TransactionType.INTERNAL_TRANSFER, TransactionType.CARD_PAYMENT, TransactionType.FUND_DEPOSIT,
            TransactionType.FUND_WITHDRAWAL));

    private CashFlowConstants() {
    }
}
