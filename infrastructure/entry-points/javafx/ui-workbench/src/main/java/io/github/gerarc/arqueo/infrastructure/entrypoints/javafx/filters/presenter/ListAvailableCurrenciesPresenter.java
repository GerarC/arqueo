package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.presenter;

import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;

import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Finds the currencies of the stored ledgers (the currencies of the accounts that have statements)
 * off the UI thread. It feeds the currency box of the top bar; a failure leaves the box as it was.
 */
public final class ListAvailableCurrenciesPresenter {

    private final GetCoverageReportServicePort coverage;
    private final Executor background;
    private final Executor ui;

    public ListAvailableCurrenciesPresenter(GetCoverageReportServicePort coverage, Executor background, Executor ui) {
        this.coverage = Objects.requireNonNull(coverage, "coverage");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Asks for the currencies, sorted by code, and hands them to the consumer on the UI thread. */
    public void load(Consumer<List<Currency>> onLoaded) {
        BackgroundCalls.run(background, ui, this::currencies, onLoaded, error -> { });
    }

    private List<Currency> currencies() {
        return coverage.getCoverageReport().accounts().stream()
                .map(AccountCoverage::currency)
                .distinct()
                .sorted(Comparator.comparing(Currency::getCurrencyCode))
                .toList();
    }
}
