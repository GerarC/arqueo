package io.github.gerarc.arqueo.domain.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FlowClassifierTest {

    private static FlowRow row(String amount, TransactionType type, boolean internal) {
        return new FlowRow(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2025, 3, 10),
                Money.of(amount, "COP"), type, internal, "synthetic");
    }

    @Test
    void flaggedInternalTransferIsInternalWhateverItsType() {
        assertThat(row("-120", TransactionType.PURCHASE, true).kind()).isEqualTo(FlowKind.INTERNAL);
    }

    @Test
    void cardPaymentAndInternalTransferTypesAreInternal() {
        assertThat(row("-300", TransactionType.CARD_PAYMENT, false).kind())
                .isEqualTo(FlowKind.INTERNAL);
        assertThat(row("-300", TransactionType.INTERNAL_TRANSFER, false).kind())
                .isEqualTo(FlowKind.INTERNAL);
    }

    @Test
    void fundDepositAndWithdrawalAreInvestments() {
        assertThat(row("-400", TransactionType.FUND_DEPOSIT, false).kind())
                .isEqualTo(FlowKind.INVESTMENT);
        assertThat(row("400", TransactionType.FUND_WITHDRAWAL, false).kind())
                .isEqualTo(FlowKind.INVESTMENT);
    }

    @Test
    void aCardRefundIsNeverIncomeEvenThoughItsAmountIsPositive() {
        assertThat(row("5", TransactionType.CARD_REFUND, false).kind()).isEqualTo(FlowKind.EXPENSE);
    }

    @Test
    void otherMovementsFollowTheirSignWhileFeesAreExpenses() {
        assertThat(row("250", TransactionType.UNCLASSIFIED, false).kind()).isEqualTo(FlowKind.INCOME);
        assertThat(row("-250", TransactionType.UNCLASSIFIED, false).kind())
                .isEqualTo(FlowKind.EXPENSE);
        assertThat(row("500", TransactionType.PAYROLL_INCOME, false).kind())
                .isEqualTo(FlowKind.INCOME);
        assertThat(row("15", TransactionType.COMMISSION, false).kind())
                .isEqualTo(FlowKind.EXPENSE);
    }
}
