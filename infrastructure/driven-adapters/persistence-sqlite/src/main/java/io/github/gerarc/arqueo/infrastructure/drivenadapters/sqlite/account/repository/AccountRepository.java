package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.repository;

import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.AccountRow;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** SQL for the account alias and link tables and the reads of the account table that go with it. */
public final class AccountRepository {

    private final Handle handle;

    public AccountRepository(Handle handle) {
        this.handle = handle;
    }

    public boolean accountExists(UUID accountId) {
        return !handle.select("SELECT 1 FROM account WHERE id = ? AND deleted_at IS NULL", accountId.toString()).map((rs, ctx) -> rs.getInt(1)).list().isEmpty();
    }

    /** The live account row. */
    public Optional<AccountRow> findAccount(UUID accountId) {
        return handle.select("SELECT id, institution_code, kind, last4, number_hash FROM account"
                                + " WHERE id = ? AND deleted_at IS NULL", accountId.toString()).map((rs, ctx) -> new AccountRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                                rs.getString(5))).list()
                .stream()
                .findFirst();
    }

    /** The live alias of the account, if it has one. */
    public Optional<String> findAlias(UUID accountId) {
        return handle.select("SELECT alias FROM account_alias WHERE account_id = ? AND deleted_at IS NULL", accountId.toString()).map((rs, ctx) -> rs.getString(1)).list()
                .stream()
                .findFirst();
    }

    /** Live aliases by account id. */
    public Map<String, String> findAliases() {
        Map<String, String> aliases = new LinkedHashMap<>();
        handle.select("SELECT account_id, alias FROM account_alias WHERE deleted_at IS NULL ORDER BY account_id").map((rs, ctx) -> aliases.put(rs.getString(1), rs.getString(2))).list();
        return aliases;
    }

    /** Live links to the previous account, by account id. */
    public Map<String, String> findLinks() {
        Map<String, String> links = new LinkedHashMap<>();
        handle.select("SELECT account_id, previous_account_id FROM account_link WHERE deleted_at IS NULL"
                        + " ORDER BY account_id").map((rs, ctx) -> links.put(rs.getString(1), rs.getString(2))).list();
        return links;
    }

    /** Inserts the link or replaces the existing one: version goes up and a removed link comes back. */
    public void upsertLink(UUID accountId, UUID previousAccountId, Instant at) {
        String now = at.toString();
        handle.execute("INSERT INTO account_link (account_id, previous_account_id, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, 1)"
                        + " ON CONFLICT(account_id) DO UPDATE SET previous_account_id = excluded.previous_account_id,"
                        + " updated_at = excluded.updated_at, version = account_link.version + 1, deleted_at = NULL", accountId.toString(), previousAccountId.toString(), now, now);
    }

    /** Soft-deletes the live link of the account. */
    public void softDeleteLink(UUID accountId, Instant at) {
        String now = at.toString();
        handle.execute("UPDATE account_link SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE account_id = ? AND deleted_at IS NULL", now, now, accountId.toString());
    }

    /** The live previous account of the account, if it has one. */
    public Optional<UUID> findLink(UUID accountId) {
        return handle.select("SELECT previous_account_id FROM account_link WHERE account_id = ? AND deleted_at IS NULL", accountId.toString()).map((rs, ctx) -> UUID.fromString(rs.getString(1))).list()
                .stream()
                .findFirst();
    }

    /** Inserts the alias or replaces the existing one: version goes up and a removed alias comes back. */
    public void upsertAlias(UUID accountId, String alias, Instant at) {
        String now = at.toString();
        handle.execute("INSERT INTO account_alias (account_id, alias, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, 1)"
                        + " ON CONFLICT(account_id) DO UPDATE SET alias = excluded.alias,"
                        + " updated_at = excluded.updated_at, version = account_alias.version + 1, deleted_at = NULL", accountId.toString(), alias, now, now);
    }

    /** Soft-deletes the live alias of the account. */
    public void softDeleteAlias(UUID accountId, Instant at) {
        String now = at.toString();
        handle.execute("UPDATE account_alias SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE account_id = ? AND deleted_at IS NULL", now, now, accountId.toString());
    }
}
