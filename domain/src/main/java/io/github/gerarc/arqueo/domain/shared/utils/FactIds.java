package io.github.gerarc.arqueo.domain.shared.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.FactIdsConstants.SEPARATOR;

/**
 * Deterministic identifiers of extracted facts: the same fact gets the same UUID on any device, because
 * the id is a name-based UUID over a canonical key string (UTF-8).
 */
public final class FactIds {

    private FactIds() {
    }

    /** Id of a document, from the SHA-256 of its file. */
    public static UUID document(String sha256) {
        return of("document", sha256);
    }

    /** Id of an account, from its institution code, kind name and number hash. */
    public static UUID account(String institutionCode, String kind, String numberHash) {
        return of("account", institutionCode, kind, numberHash);
    }

    /** Id of an account, from its identity. */
    public static UUID account(Account account) {
        return account(account.institution().code(), account.kind().name(), account.numberHash());
    }

    /** Id of the n-th statement found in a document. */
    public static UUID statement(UUID documentId, int ordinal) {
        return of("statement", documentId.toString(), String.valueOf(ordinal));
    }

    /** Id of a movement of an account, from its identity key (see MovementKey). */
    public static UUID movement(UUID accountId, String identityKey) {
        return of("movement", accountId.toString(), identityKey);
    }

    /** Id of one row of one statement that mentions a movement. */
    public static UUID movementSource(UUID statementId, int rowOrdinal) {
        return of("movementSource", statementId.toString(), String.valueOf(rowOrdinal));
    }

    /** Id of a named figure of a statement. */
    public static UUID figure(UUID statementId, String name) {
        return of("figure", statementId.toString(), name);
    }

    private static UUID of(String type, String... parts) {
        StringBuilder key = new StringBuilder(type);
        for (String part : parts) {
            key.append(SEPARATOR).append(Objects.requireNonNull(part, "part"));
        }
        return UUID.nameUUIDFromBytes(key.toString().getBytes(StandardCharsets.UTF_8));
    }
}
