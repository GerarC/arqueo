package io.github.gerarc.arqueo.domain.account.model;

import io.github.gerarc.arqueo.domain.shared.utils.FactIds;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;

import static io.github.gerarc.arqueo.domain.account.utils.constants.AccountConstants.*;

/**
 * Identifies one of the user's accounts without keeping its full number, which is personal data.
 *
 * @param institution the institution that holds the account
 * @param kind        the kind of product
 * @param last4       the last digits of the account number (up to four), for display
 * @param numberHash  lowercase hex SHA-256 of {@code institutionCode:fullNumber}; distinguishes accounts
 *                    that end in the same digits; an account number is short, so the hash can be
 *                    reversed by brute force and is not a secret
 */
public record Account(Institution institution, AccountKind kind, String last4, String numberHash) {

    /** The deterministic id of this account, the same on any device. */
    public UUID id() {
        return FactIds.account(institution.code(), kind.name(), numberHash);
    }

    /**
     * Builds the identity of an account from its full number, which is hashed and never kept.
     *
     * @param fullNumber the complete account number as printed in the document
     */
    public static Account identify(Institution institution, AccountKind kind, String fullNumber) {
        Objects.requireNonNull(institution, "institution");
        if (fullNumber == null || fullNumber.isBlank()) {
            throw new IllegalArgumentException("fullNumber must not be blank");
        }
        String last4 = fullNumber.substring(Math.max(0, fullNumber.length() - 4));
        return new Account(institution, kind, last4, sha256Hex(institution.code() + ":" + fullNumber));
    }

    /**
     * Builds the identity of an account whose statements print no full number, such as a credit card that only
     * shows its last four digits: institution, kind and those digits identify it.
     *
     * @param last4 the last four digits of the physical card
     */
    public static Account identifyByLast4(Institution institution, AccountKind kind, String last4) {
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(kind, "kind");
        if (last4 == null || !CARD_LAST4.matcher(last4).matches()) {
            throw new IllegalArgumentException("last4 must be exactly four digits");
        }
        return new Account(institution, kind, last4, sha256Hex(institution.code() + ":" + kind.name() + ":" + last4));
    }

    private static String sha256Hex(String text) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", e);
        }
    }

    public Account {
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(kind, "kind");
        if (last4 == null || !LAST4.matcher(last4).matches()) {
            throw new IllegalArgumentException("last4 must have 1 to 4 letters or digits");
        }
        if (numberHash == null || !SHA256_HEX.matcher(numberHash).matches()) {
            throw new IllegalArgumentException("numberHash must be a lowercase hex SHA-256");
        }
    }
}
