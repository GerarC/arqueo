package io.github.gerarc.arqueo.application.account.extension;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.data.extension.EntityWriter;
import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.account.model.UpdateAccountAliasCommand;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.ENTITY_ACCOUNT;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.FIELD_ALIAS;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;

/** The only editable part of an account is the alias the user gives it; an empty alias removes it. */
public final class AccountAliasWriter implements EntityWriter {

    private final UpdateAccountAliasServicePort update;
    private final AccountQueryPort queries;

    public AccountAliasWriter(UpdateAccountAliasServicePort update, AccountQueryPort queries) {
        this.update = Objects.requireNonNull(update, "update");
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public String entity() {
        return ENTITY_ACCOUNT;
    }

    @Override
    public Set<String> editableFields() {
        return Set.of(FIELD_ALIAS);
    }

    @Override
    public boolean exists(String id) {
        return queries.findAccount(uuid(id)).isPresent();
    }

    @Override
    public Map<String, String> current(String id) {
        Map<String, String> state = new HashMap<>();
        queries.findAccount(uuid(id)).flatMap(AccountSummary::alias).ifPresent(alias -> state.put(FIELD_ALIAS, alias));
        return state;
    }

    @Override
    public void apply(String id, Map<String, String> values) {
        update.updateAccountAlias(new UpdateAccountAliasCommand(uuid(id), Optional.ofNullable(values.get(FIELD_ALIAS))));
    }

    private static UUID uuid(String text) {
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException _) {
            throw new DataQueryException(BAD_VALUE, "id");
        }
    }
}
