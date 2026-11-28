package io.github.gerarc.arqueo.domain.account.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;

class AccountTest {

    private static final Institution BANK = new Institution("testbank");
    private static final Institution OTHER_BANK = new Institution("otherbank");
    private static final String FULL_NUMBER = "51020304567";

    private static String expectedHash(String institutionCode, String fullNumber) throws NoSuchAlgorithmException {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest((institutionCode + ":" + fullNumber).getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }

    private static String validHash() {
        return "a".repeat(64);
    }

    @Test
    void identifyKeepsOnlyTheLastFourCharactersAsLast4() {
        Account account = Account.identify(BANK, AccountKind.SAVINGS, FULL_NUMBER);

        assertThat(account.last4()).isEqualTo("4567");
        assertThat(account.institution()).isEqualTo(BANK);
        assertThat(account.kind()).isEqualTo(AccountKind.SAVINGS);
    }

    @Test
    void identifyUsesTheWholeNumberAsLast4WhenItIsShorterThanFour() {
        assertThat(Account.identify(BANK, AccountKind.CREDIT_CARD, "912").last4()).isEqualTo("912");
        assertThat(Account.identify(BANK, AccountKind.CREDIT_CARD, "7").last4()).isEqualTo("7");
    }

    @Test
    void identifyUsesTheWholeNumberAsLast4WhenItHasExactlyFourCharacters() {
        assertThat(Account.identify(BANK, AccountKind.SAVINGS, "1234").last4()).isEqualTo("1234");
    }

    @Test
    void numberHashIsTheLowercaseHexSha256OfInstitutionAndFullNumber() throws NoSuchAlgorithmException {
        Account account = Account.identify(BANK, AccountKind.SAVINGS, FULL_NUMBER);

        assertThat(account.numberHash()).isEqualTo(expectedHash("testbank", FULL_NUMBER));
        assertThat(account.numberHash()).matches("[0-9a-f]{64}");
    }

    @Test
    void twoNumbersEndingInTheSameDigitsGiveDifferentHashes() {
        Account first = Account.identify(BANK, AccountKind.SAVINGS, "90000014567");
        Account second = Account.identify(BANK, AccountKind.SAVINGS, "80000024567");

        assertThat(first.last4()).isEqualTo(second.last4()).isEqualTo("4567");
        assertThat(first.numberHash()).isNotEqualTo(second.numberHash());
    }

    @Test
    void theSameNumberAtAnotherInstitutionGivesADifferentHash() {
        Account here = Account.identify(BANK, AccountKind.SAVINGS, FULL_NUMBER);
        Account there = Account.identify(OTHER_BANK, AccountKind.SAVINGS, FULL_NUMBER);

        assertThat(here.numberHash()).isNotEqualTo(there.numberHash());
    }

    @Test
    void fullNumberDoesNotAppearInToString() {
        Account account = Account.identify(BANK, AccountKind.SAVINGS, FULL_NUMBER);

        assertThat(account.toString()).doesNotContain(FULL_NUMBER);
    }

    @Test
    void identifyRejectsNullOrBlankNumbers() {
        assertThatThrownBy(() -> Account.identify(BANK, AccountKind.SAVINGS, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Account.identify(BANK, AccountKind.SAVINGS, ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Account.identify(BANK, AccountKind.SAVINGS, "   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsEmptyLast4() {
        assertThatThrownBy(() -> new Account(BANK, AccountKind.SAVINGS, "", validHash()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsLast4LongerThanFourCharacters() {
        assertThatThrownBy(() -> new Account(BANK, AccountKind.SAVINGS, "12345", validHash()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsHashOfWrongLength() {
        assertThatThrownBy(() -> new Account(BANK, AccountKind.SAVINGS, "4567", "a".repeat(63)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsUpperCaseHash() {
        assertThatThrownBy(() -> new Account(BANK, AccountKind.SAVINGS, "4567", "A".repeat(64)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorAcceptsAValidIdentity() {
        Account account = new Account(BANK, AccountKind.INVESTMENT_FUND, "4567", validHash());

        assertThat(account.last4()).isEqualTo("4567");
        assertThat(account.numberHash()).isEqualTo(validHash());
    }
}
