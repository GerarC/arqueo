package io.github.gerarc.arqueo.domain.portfolio.api;

import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;

import java.util.Optional;

/** Builds the portfolio held at the brokers from the stored statements; empty when there is no brokerage statement. */
public interface GetPortfolioServicePort {

    Optional<Portfolio> getPortfolio();
}
