package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.repository;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.AccountRow;

import java.sql.Connection;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** SQL for the account alias and link tables and the reads of the account table that go with it. */
public final class AccountRepository {

    private final Connection connection;

    public AccountRepository(Connection connection) {
        this.connection = connection;
    }

    public boolean accountExists(UUID accountId) {
        return !Jdbc.query(connection,
                "SELECT 1 FROM account WHERE id = ? AND deleted_at IS NULL", rs -> rs.getInt(1),
                accountId.toString()).isEmpty();
    }

    /** The live account row. */
    public Optional<AccountRow> findAccount(UUID accountId) {
        return Jdbc.query(connection,
                        "SELECT id, institution_code, kind, last4, number_hash FROM account"
                                + " WHERE id = ? AND deleted_at IS NULL",
                        rs -> new AccountRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                                rs.getString(5)),
                        accountId.toString())
                .stream()
                .findFirst();
    }

    /** The live alias of the account, if it has one. */
    public Optional<String> findAlias(UUID accountId) {
        return Jdbc.query(connection,
                        "SELECT alias FROM account_alias WHERE account_id = ? AND deleted_at IS NULL",
                        rs -> rs.getString(1), accountId.toString())
                .stream()
                .findFirst();
    }

    /** Live aliases by account id. */
    public Map<String, String> findAliases() {
        Map<String, String> aliases = new LinkedHashMap<>();
        Jdbc.query(connection,
                "SELECT account_id, alias FROM account_alias WHERE deleted_at IS NULL ORDER BY account_id",
                rs -> aliases.put(rs.getString(1), rs.getString(2)));
        return aliases;
    }

    /** Live links to the previous account, by account id. */
    public Map<String, String> findLinks() {
        Map<String, String> links = new LinkedHashMap<>();
        Jdbc.query(connection,
                "SELECT account_id, previous_account_id FROM account_link WHERE deleted_at IS NULL"
                        + " ORDER BY account_id",
                rs -> links.put(rs.getString(1), rs.getString(2)));
        return links;
    }

    /** Inserts the link or replaces the existing one: version goes up and a removed link comes back. */
    public void upsertLink(UUID accountId, UUID previousAccountId, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "INSERT INTO account_link (account_id, previous_account_id, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, 1)"
                        + " ON CONFLICT(account_id) DO UPDATE SET previous_account_id = excluded.previous_account_id,"
                        + " updated_at = excluded.updated_at, version = account_link.version + 1, deleted_at = NULL",
                accountId.toString(), previousAccountId.toString(), now, now);
    }

    /** Soft-deletes the live link of the account. */
    public void softDeleteLink(UUID accountId, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "UPDATE account_link SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE account_id = ? AND deleted_at IS NULL",
                now, now, accountId.toString());
    }

    /** The live previous account of the account, if it has one. */
    public Optional<UUID> findLink(UUID accountId) {
        return Jdbc.query(connection,
                        "SELECT previous_account_id FROM account_link WHERE account_id = ? AND deleted_at IS NULL",
                        rs -> UUID.fromString(rs.getString(1)), accountId.toString())
                .stream()
                .findFirst();
    }

    /** Inserts the alias or replaces the existing one: version goes up and a removed alias comes back. */
    public void upsertAlias(UUID accountId, String alias, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "INSERT INTO account_alias (account_id, alias, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, 1)"
                        + " ON CONFLICT(account_id) DO UPDATE SET alias = excluded.alias,"
                        + " updated_at = excluded.updated_at, version = account_alias.version + 1, deleted_at = NULL",
                accountId.toString(), alias, now, now);
    }

    /** Soft-deletes the live alias of the account. */
    public void softDeleteAlias(UUID accountId, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "UPDATE account_alias SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE account_id = ? AND deleted_at IS NULL",
                now, now, accountId.toString());
    }
}
