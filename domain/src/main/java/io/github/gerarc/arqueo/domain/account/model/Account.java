package io.github.gerarc.arqueo.domain.account.model;

import static io.github.gerarc.arqueo.domain.account.utils.constants.AccountConstants.CARD_LAST4;
import static io.github.gerarc.arqueo.domain.account.utils.constants.AccountConstants.LAST4;
import static io.github.gerarc.arqueo.domain.account.utils.constants.AccountConstants.SHA256_HEX;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/**
 * Identifies one of the user's accounts without keeping its full number, which is personal data.
 *
 * @param institution the institution that holds the account
 * @param kind        the kind of product
 * @param last4       the last digits of the account number (up to four), for display
 * @param numberHash  lowercase hex SHA-256 of {@code institutionCode:fullNumber}; distinguishes accounts
 *                    that end in the same digits (see ADR 0015 for its limits)
 */
public record Account(Institution institution, AccountKind kind, String last4, String numberHash) {

    /**
     * Builds the identity of an account from its full number, which is hashed and never kept (ADR 0015).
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
     * shows its last four digits (ADR 0024): institution, kind and those digits identify it.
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
