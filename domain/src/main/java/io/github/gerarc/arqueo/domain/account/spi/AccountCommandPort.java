package io.github.gerarc.arqueo.domain.account.spi;

import java.time.Instant;
import java.util.UUID;

/** Writes of user-editable account data. */
public interface AccountCommandPort {

    /** Whether a live account with this id exists. */
    boolean accountExists(UUID accountId);

    /** Stores the alias: inserts it, or replaces the existing one (also reviving a removed one), version + 1. */
    void saveAlias(UUID accountId, String alias, Instant at);

    /** Soft-deletes the alias of the account, if it has one, version + 1. */
    void removeAlias(UUID accountId, Instant at);

    /** Stores the link to the previous account: inserts it, or replaces the existing one (reviving a removed one). */
    void saveLink(UUID accountId, UUID previousAccountId, Instant at);

    /** Soft-deletes the link of the account, if it has one, version + 1. */
    void removeLink(UUID accountId, Instant at);
}
