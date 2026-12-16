package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.mapper.AccountMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.repository.AccountRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.util.*;

/** SQLite implementation of {@link AccountQueryPort}. One handle per call. */
public final class AccountQueryAdapter implements AccountQueryPort {

    private final SqliteDatabase database;
    private final AccountMapper mapper = new AccountMapper();

    public AccountQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public Map<UUID, String> findAliases() {
        return database.jdbi().withHandle(handle -> {
            Map<UUID, String> aliases = new LinkedHashMap<>();
            new AccountRepository(handle).findAliases()
                    .forEach((id, alias) -> aliases.put(UUID.fromString(id), alias));
            return aliases;
        });
    }

    @Override
    public Map<UUID, UUID> findLinks() {
        return database.jdbi().withHandle(handle -> {
            Map<UUID, UUID> links = new LinkedHashMap<>();
            new AccountRepository(handle).findLinks()
                    .forEach((id, previous) -> links.put(UUID.fromString(id), UUID.fromString(previous)));
            return links;
        });
    }

    @Override
    public Optional<AccountSummary> findAccount(UUID accountId) {
        return database.jdbi().withHandle(handle -> {
            AccountRepository repository = new AccountRepository(handle);
            return repository.findAccount(accountId)
                    .map(row -> mapper.toSummary(row, repository.findAlias(accountId), repository.findLink(accountId)));
        });
    }
}
