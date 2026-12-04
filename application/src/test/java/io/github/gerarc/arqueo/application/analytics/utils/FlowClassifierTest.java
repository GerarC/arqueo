package io.github.gerarc.arqueo.application.analytics.utils;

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
        assertThat(FlowClassifier.classify(row("-120", TransactionType.PURCHASE, true))).isEqualTo(FlowKind.INTERNAL);
    }

    @Test
    void cardPaymentAndInternalTransferTypesAreInternal() {
        assertThat(FlowClassifier.classify(row("-300", TransactionType.CARD_PAYMENT, false)))
                .isEqualTo(FlowKind.INTERNAL);
        assertThat(FlowClassifier.classify(row("-300", TransactionType.INTERNAL_TRANSFER, false)))
                .isEqualTo(FlowKind.INTERNAL);
    }

    @Test
    void fundDepositAndWithdrawalAreInvestments() {
        assertThat(FlowClassifier.classify(row("-400", TransactionType.FUND_DEPOSIT, false)))
                .isEqualTo(FlowKind.INVESTMENT);
        assertThat(FlowClassifier.classify(row("400", TransactionType.FUND_WITHDRAWAL, false)))
                .isEqualTo(FlowKind.INVESTMENT);
    }

    @Test
    void aCardRefundIsNeverIncomeEvenThoughItsAmountIsPositive() {
        assertThat(FlowClassifier.classify(row("5", TransactionType.CARD_REFUND, false))).isEqualTo(FlowKind.EXPENSE);
    }

    @Test
    void otherMovementsFollowTheirSignWhileFeesAreExpenses() {
        assertThat(FlowClassifier.classify(row("250", TransactionType.UNCLASSIFIED, false))).isEqualTo(FlowKind.INCOME);
        assertThat(FlowClassifier.classify(row("-250", TransactionType.UNCLASSIFIED, false)))
                .isEqualTo(FlowKind.EXPENSE);
        assertThat(FlowClassifier.classify(row("500", TransactionType.PAYROLL_INCOME, false)))
                .isEqualTo(FlowKind.INCOME);
        assertThat(FlowClassifier.classify(row("15", TransactionType.COMMISSION, false)))
                .isEqualTo(FlowKind.EXPENSE);
    }
}
