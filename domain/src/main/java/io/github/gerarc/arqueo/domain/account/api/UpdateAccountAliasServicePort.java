package io.github.gerarc.arqueo.domain.account.api;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.UpdateAccountAliasCommand;

/** Sets, changes or removes the user's own name for an account. */
public interface UpdateAccountAliasServicePort {

    /**
     * Applies the alias after normalising it (outer whitespace removed, inner runs of spaces collapsed); an empty
     * or blank alias removes it.
     *
     * @return the account with its alias after the change
     * @throws io.github.gerarc.arqueo.domain.account.exception.AccountNotFoundException if the account is unknown
     * @throws io.github.gerarc.arqueo.domain.account.exception.InvalidAliasException if the alias is too long or
     *         has control characters
     */
    AccountSummary updateAccountAlias(UpdateAccountAliasCommand command);
}
