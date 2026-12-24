package io.github.gerarc.arqueo.application.account.usecase;

import io.github.gerarc.arqueo.domain.account.api.ListAccountAliasesServicePort;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** The aliases by account id. */
public final class ListAccountAliasesUseCase implements ListAccountAliasesServicePort {

    private final AccountQueryPort queries;

    public ListAccountAliasesUseCase(AccountQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public Map<UUID, String> listAccountAliases() {
        return queries.findAliases();
    }
}
