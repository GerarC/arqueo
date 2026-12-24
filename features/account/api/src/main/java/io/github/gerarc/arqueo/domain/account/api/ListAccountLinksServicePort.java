package io.github.gerarc.arqueo.domain.account.api;

import java.util.Map;
import java.util.UUID;

/** The links to the previous account, by account id. */
public interface ListAccountLinksServicePort {

    Map<UUID, UUID> listAccountLinks();
}
