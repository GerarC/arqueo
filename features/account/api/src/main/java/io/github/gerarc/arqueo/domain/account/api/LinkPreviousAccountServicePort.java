package io.github.gerarc.arqueo.domain.account.api;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.LinkPreviousAccountCommand;

/** Sets, changes or removes the link from an account to the previous account it continues. */
public interface LinkPreviousAccountServicePort {

    /**
     * Applies the link; an empty previous account id removes it.
     *
     * @return the account with its link after the change
     * @throws io.github.gerarc.arqueo.domain.account.exception.AccountNotFoundException if either account is unknown
     * @throws io.github.gerarc.arqueo.domain.account.exception.InvalidAccountLinkException if the link is to the
     *         same account, to an account of another kind, closes a cycle or the previous account already has a
     *         successor
     */
    AccountSummary linkPreviousAccount(LinkPreviousAccountCommand command);
}
