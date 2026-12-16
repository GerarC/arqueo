package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter;

import io.github.gerarc.arqueo.domain.account.spi.AccountCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.repository.AccountRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link AccountCommandPort}. One handle per call. */
public final class AccountCommandAdapter implements AccountCommandPort {

    private final SqliteDatabase database;

    public AccountCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public boolean accountExists(UUID accountId) {
        return database.jdbi().withHandle(handle -> new AccountRepository(handle).accountExists(accountId));
    }

    @Override
    public void saveAlias(UUID accountId, String alias, Instant at) {
        database.jdbi().useHandle(handle -> new AccountRepository(handle).upsertAlias(accountId, alias, at));
    }

    @Override
    public void saveLink(UUID accountId, UUID previousAccountId, Instant at) {
        database.jdbi().useHandle(handle -> new AccountRepository(handle).upsertLink(accountId, previousAccountId, at));
    }

    @Override
    public void removeLink(UUID accountId, Instant at) {
        database.jdbi().useHandle(handle -> new AccountRepository(handle).softDeleteLink(accountId, at));
    }

    @Override
    public void removeAlias(UUID accountId, Instant at) {
        database.jdbi().useHandle(handle -> new AccountRepository(handle).softDeleteAlias(accountId, at));
    }
}
