package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.mapper;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.mapper.StatementMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.AccountRow;

import java.util.Optional;
import java.util.UUID;

/** Maps account rows to domain models. */
public final class AccountMapper {

    private final StatementMapper statements = new StatementMapper();

    public AccountSummary toSummary(AccountRow row, Optional<String> alias, Optional<UUID> previousAccountId) {
        return new AccountSummary(UUID.fromString(row.id()), statements.toAccount(row), alias, previousAccountId);
    }
}
