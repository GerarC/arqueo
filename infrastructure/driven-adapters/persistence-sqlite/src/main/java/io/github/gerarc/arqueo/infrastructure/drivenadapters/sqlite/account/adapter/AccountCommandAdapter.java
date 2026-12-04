package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter;

import io.github.gerarc.arqueo.domain.account.spi.AccountCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.repository.AccountRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link AccountCommandPort}. One connection per call. */
public final class AccountCommandAdapter implements AccountCommandPort {

    private final SqliteDatabase database;

    public AccountCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public boolean accountExists(UUID accountId) {
        try (Connection connection = database.connect()) {
            return new AccountRepository(connection).accountExists(accountId);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void saveAlias(UUID accountId, String alias, Instant at) {
        try (Connection connection = database.connect()) {
            new AccountRepository(connection).upsertAlias(accountId, alias, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void saveLink(UUID accountId, UUID previousAccountId, Instant at) {
        try (Connection connection = database.connect()) {
            new AccountRepository(connection).upsertLink(accountId, previousAccountId, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void removeLink(UUID accountId, Instant at) {
        try (Connection connection = database.connect()) {
            new AccountRepository(connection).softDeleteLink(accountId, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void removeAlias(UUID accountId, Instant at) {
        try (Connection connection = database.connect()) {
            new AccountRepository(connection).softDeleteAlias(accountId, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
