package io.github.gerarc.arqueo.domain.account.model;

import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountSummaryTest {

    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");

    @Test
    void theAliasIsOptionalAndMayBeEmpty() {
        AccountSummary summary = new AccountSummary(FactIds.account(SAVINGS), SAVINGS, Optional.empty());

        assertThat(summary.alias()).isEmpty();
    }

    @Test
    void theAliasIsKept() {
        AccountSummary summary = new AccountSummary(FactIds.account(SAVINGS), SAVINGS, Optional.of("Main savings"));

        assertThat(summary.alias()).contains("Main savings");
    }

    @Test
    void theAliasMustBeAnOptionalNotNull() {
        assertThatThrownBy(() -> new AccountSummary(FactIds.account(SAVINGS), SAVINGS, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("alias");
    }

    @Test
    void theIdAndTheAccountAreRequired() {
        assertThatThrownBy(() -> new AccountSummary(null, SAVINGS, Optional.empty()))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new AccountSummary(FactIds.account(SAVINGS), null, Optional.empty()))
                .isInstanceOf(NullPointerException.class);
    }
}
