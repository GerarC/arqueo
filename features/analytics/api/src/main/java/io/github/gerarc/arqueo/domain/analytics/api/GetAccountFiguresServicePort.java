package io.github.gerarc.arqueo.domain.analytics.api;

import io.github.gerarc.arqueo.domain.analytics.model.AccountFigures;
import java.util.Optional;
import java.util.UUID;

/** The average balance and the rates of an account, from its newest statement of a year that prints either. */
public interface GetAccountFiguresServicePort {

    Optional<AccountFigures> getAccountFigures(UUID accountId, int year);
}
