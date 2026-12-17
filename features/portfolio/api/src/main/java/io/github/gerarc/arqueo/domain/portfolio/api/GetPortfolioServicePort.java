package io.github.gerarc.arqueo.domain.portfolio.api;

import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;

import java.util.Optional;

/** Builds what the person holds (shares, funds, cash) from the stored statements; empty when there is none. */
public interface GetPortfolioServicePort {

    Optional<Portfolio> getPortfolio();
}
