package io.github.gerarc.arqueo.domain.account.exception;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AccountExceptionsTest {

    @Test
    void aTooLongAliasCarriesItsCodeAndTheMaximumLength() {
        InvalidAliasException error = InvalidAliasException.tooLong(60);

        assertThat(error.code()).isEqualTo("account.alias.tooLong");
        assertThat(error.params()).isEqualTo(Map.of("max", "60"));
    }

    @Test
    void anInvalidAliasCarriesItsCodeWithoutParameters() {
        InvalidAliasException error = InvalidAliasException.invalid();

        assertThat(error.code()).isEqualTo("account.alias.invalid");
        assertThat(error.params()).isEmpty();
    }

    @Test
    void aMissingAccountCarriesItsIdAsAParameter() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000042");

        AccountNotFoundException error = new AccountNotFoundException(id);

        assertThat(error.code()).isEqualTo("account.notFound");
        assertThat(error.params()).isEqualTo(Map.of("accountId", "00000000-0000-0000-0000-000000000042"));
    }
}
