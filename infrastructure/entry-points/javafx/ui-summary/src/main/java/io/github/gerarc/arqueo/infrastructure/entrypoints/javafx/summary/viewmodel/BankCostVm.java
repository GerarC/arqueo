package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel;

public record BankCostVm(String year, String account, String interestEarned, String investmentReturn,
        String interestCharged, String fees, String taxes) {
}
