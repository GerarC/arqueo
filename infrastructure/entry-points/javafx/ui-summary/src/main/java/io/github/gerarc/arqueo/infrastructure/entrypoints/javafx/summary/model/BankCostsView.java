package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.BankCostVm;

import java.util.List;

public interface BankCostsView {

    /** The rows to show under the summary; none hides the table. */
    void showCosts(List<BankCostVm> rows);
}
