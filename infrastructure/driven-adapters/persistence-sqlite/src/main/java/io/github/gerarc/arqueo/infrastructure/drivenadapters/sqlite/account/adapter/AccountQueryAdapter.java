package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.mapper.AccountMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.repository.AccountRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** SQLite implementation of {@link AccountQueryPort}. One connection per call. */
public final class AccountQueryAdapter implements AccountQueryPort {

    private final SqliteDatabase database;
    private final AccountMapper mapper = new AccountMapper();

    public AccountQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public Map<UUID, String> findAliases() {
        try (Connection connection = database.connect()) {
            Map<UUID, String> aliases = new LinkedHashMap<>();
            new AccountRepository(connection).findAliases()
                    .forEach((id, alias) -> aliases.put(UUID.fromString(id), alias));
            return aliases;
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public Map<UUID, UUID> findLinks() {
        try (Connection connection = database.connect()) {
            Map<UUID, UUID> links = new LinkedHashMap<>();
            new AccountRepository(connection).findLinks()
                    .forEach((id, previous) -> links.put(UUID.fromString(id), UUID.fromString(previous)));
            return links;
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public Optional<AccountSummary> findAccount(UUID accountId) {
        try (Connection connection = database.connect()) {
            AccountRepository repository = new AccountRepository(connection);
            return repository.findAccount(accountId)
                    .map(row -> mapper.toSummary(row, repository.findAlias(accountId), repository.findLink(accountId)));
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
