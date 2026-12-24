package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HistoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HoldingVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.SectionVm;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;

/** What the Portfolio view shows. The gain figures are null when no share has a cost. */
public record PortfolioVm(
        Currency currency,
        LocalDate asOf,
        List<HoldingVm> holdings,
        List<SectionVm> sections,
        BigDecimal equity,
        BigDecimal funds,
        BigDecimal cash,
        BigDecimal total,
        BigDecimal equityGain,
        BigDecimal equityGainPercent,
        List<HistoryVm> history,
        List<FundRatesVm> fundRates) {
}
