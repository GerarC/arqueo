package io.github.gerarc.arqueo.application.account.usecase;

import io.github.gerarc.arqueo.domain.account.api.ListAccountLinksServicePort;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** The links to the previous account, by account id. */
public final class ListAccountLinksUseCase implements ListAccountLinksServicePort {

    private final AccountQueryPort queries;

    public ListAccountLinksUseCase(AccountQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public Map<UUID, UUID> listAccountLinks() {
        return queries.findLinks();
    }
}
