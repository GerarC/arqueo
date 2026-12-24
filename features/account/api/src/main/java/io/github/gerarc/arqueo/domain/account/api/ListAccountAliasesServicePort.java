package io.github.gerarc.arqueo.domain.account.api;

import java.util.Map;
import java.util.UUID;

/** The aliases by account id. */
public interface ListAccountAliasesServicePort {

    Map<UUID, String> listAccountAliases();
}
