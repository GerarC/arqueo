package io.github.gerarc.arqueo.domain.shared.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FactIdsTest {

    private static final String HASH_A = "a".repeat(64);
    private static final String HASH_B = "b".repeat(64);

    @Test
    void theSameFactAlwaysGetsTheSameId() {
        assertThat(FactIds.document(HASH_A)).isEqualTo(FactIds.document(HASH_A));
        assertThat(FactIds.account("example-bank", "SAVINGS", HASH_A))
                .isEqualTo(FactIds.account("example-bank", "SAVINGS", HASH_A));
        assertThat(FactIds.movement(UUID.nameUUIDFromBytes(new byte[] {1}), "KEY"))
                .isEqualTo(FactIds.movement(UUID.nameUUIDFromBytes(new byte[] {1}), "KEY"));
    }

    @Test
    void differentInputsGiveDifferentIds() {
        assertThat(FactIds.document(HASH_A)).isNotEqualTo(FactIds.document(HASH_B));
        assertThat(FactIds.account("example-bank", "SAVINGS", HASH_A))
                .isNotEqualTo(FactIds.account("example-card", "SAVINGS", HASH_A));
        assertThat(FactIds.account("example-bank", "SAVINGS", HASH_A))
                .isNotEqualTo(FactIds.account("example-bank", "CREDIT_CARD", HASH_A));
        assertThat(FactIds.account("example-bank", "SAVINGS", HASH_A))
                .isNotEqualTo(FactIds.account("example-bank", "SAVINGS", HASH_B));
    }

    @Test
    void partsAreSeparatedSoThatShiftedBoundariesDoNotCollide() {
        assertThat(FactIds.account("ab", "c", HASH_A)).isNotEqualTo(FactIds.account("a", "bc", HASH_A));
    }

    @Test
    void eachFactoryGivesADifferentIdForTheSameTextualInput() {
        UUID document = FactIds.document(HASH_A);
        UUID statement = FactIds.statement(document, 1);
        UUID movementSource = FactIds.movementSource(document, 1);
        UUID figure = FactIds.figure(document, "1");

        assertThat(statement).isNotEqualTo(movementSource);
        assertThat(statement).isNotEqualTo(figure);
        assertThat(movementSource).isNotEqualTo(figure);
        assertThat(FactIds.document(document.toString())).isNotEqualTo(statement);
    }

    @Test
    void statementOrdinalsAndRowOrdinalsDistinguishSiblings() {
        UUID document = FactIds.document(HASH_A);

        assertThat(FactIds.statement(document, 1)).isNotEqualTo(FactIds.statement(document, 2));
        assertThat(FactIds.movementSource(document, 1)).isNotEqualTo(FactIds.movementSource(document, 2));
        assertThat(FactIds.figure(document, "OPENING")).isNotEqualTo(FactIds.figure(document, "CLOSING"));
    }

    @Test
    void movementIdsDependOnTheAccountAndTheKey() {
        UUID account = FactIds.account("example-bank", "SAVINGS", HASH_A);
        UUID otherAccount = FactIds.account("example-bank", "SAVINGS", HASH_B);

        assertThat(FactIds.movement(account, "KEY-1")).isNotEqualTo(FactIds.movement(account, "KEY-2"));
        assertThat(FactIds.movement(account, "KEY-1")).isNotEqualTo(FactIds.movement(otherAccount, "KEY-1"));
    }

    @Test
    void accountFromTheModelMatchesTheAccountFromItsParts() {
        Account account = Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");

        assertThat(FactIds.account(account))
                .isEqualTo(FactIds.account("example-bank", "SAVINGS", account.numberHash()));
    }

    @Test
    void rejectsMissingParts() {
        assertThatThrownBy(() -> FactIds.account(null, "SAVINGS", HASH_A))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FactIds.account("example-bank", "SAVINGS", null))
                .isInstanceOf(NullPointerException.class);
    }
}
