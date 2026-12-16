package io.github.gerarc.arqueo.domain.account.spi;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Reads of accounts, their aliases and their links. */
public interface AccountQueryPort {

    /** The live aliases by account id. */
    Map<UUID, String> findAliases();

    /** The live links to the previous account, by account id. */
    Map<UUID, UUID> findLinks();

    /** The account with this id and its live alias, if the account exists. */
    Optional<AccountSummary> findAccount(UUID accountId);
}
