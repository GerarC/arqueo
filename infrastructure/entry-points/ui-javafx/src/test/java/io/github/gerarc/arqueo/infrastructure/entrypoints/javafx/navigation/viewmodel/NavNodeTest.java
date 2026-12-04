package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearNode;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NavNodeTest {

    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-4000-8000-0000000000aa");
    private static final UUID OTHER_ACCOUNT = UUID.fromString("00000000-0000-4000-8000-0000000000bb");

    @Test
    void accountNodesAreTheSameWhenYearAndAccountMatchEvenIfTheTextsChanged() {
        AccountNode before = new AccountNode(2025, ACCOUNT, "Old name", "Old tooltip", Optional.of("Old name"), Optional.empty(), AccountKind.SAVINGS);
        AccountNode after = new AccountNode(2025, ACCOUNT, "New name", "New tooltip", Optional.of("New name"), Optional.empty(), AccountKind.SAVINGS);

        assertThat(after).isEqualTo(before);
        assertThat(after.hashCode()).isEqualTo(before.hashCode());
    }

    @Test
    void sameAccountInAnotherYearIsAnotherNode() {
        AccountNode in2025 = new AccountNode(2025, ACCOUNT, "Savings", "Savings", Optional.empty(), Optional.empty(), AccountKind.SAVINGS);
        AccountNode in2026 = new AccountNode(2026, ACCOUNT, "Savings", "Savings", Optional.empty(), Optional.empty(), AccountKind.SAVINGS);

        assertThat(in2026).isNotEqualTo(in2025);
    }

    @Test
    void differentAccountInTheSameYearIsAnotherNode() {
        AccountNode first = new AccountNode(2025, ACCOUNT, "Savings", "Savings", Optional.empty(), Optional.empty(), AccountKind.SAVINGS);
        AccountNode second = new AccountNode(2025, OTHER_ACCOUNT, "Savings", "Savings", Optional.empty(), Optional.empty(), AccountKind.SAVINGS);

        assertThat(second).isNotEqualTo(first);
    }

    @Test
    void yearNodeIsIdentifiedByItsYear() {
        assertThat(new YearNode(2025)).isEqualTo(new YearNode(2025));
        assertThat(new YearNode(2025).year()).isEqualTo(2025);
    }

    @Test
    void accountNodeRequiresAnAccountId() {
        assertThatThrownBy(() -> new AccountNode(2025, null, "x", "x", Optional.empty(), Optional.empty(), AccountKind.SAVINGS))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void institutionNodesAreTheSameWhenYearAndCodeMatchEvenIfTheLabelChanged() {
        InstitutionNode english = new InstitutionNode(2025, "acme", "Acme");
        InstitutionNode spanish = new InstitutionNode(2025, "acme", "Acme S.A.");

        assertThat(spanish).isEqualTo(english);
        assertThat(spanish.hashCode()).isEqualTo(english.hashCode());
    }

    @Test
    void institutionNodesDifferByYearOrByCode() {
        InstitutionNode base = new InstitutionNode(2025, "acme", "Acme");

        assertThat(new InstitutionNode(2026, "acme", "Acme")).isNotEqualTo(base);
        assertThat(new InstitutionNode(2025, "other", "Acme")).isNotEqualTo(base);
    }

    @Test
    void institutionNodeIsNeverEqualToAYearNodeOrAnAccountNode() {
        InstitutionNode institution = new InstitutionNode(2025, "acme", "Acme");

        assertThat(institution).isNotEqualTo(new YearNode(2025));
        assertThat(institution).isNotEqualTo(new AccountNode(2025, ACCOUNT, "x", "x", Optional.empty(), Optional.empty(), AccountKind.SAVINGS));
    }

    @Test
    void institutionNodeRequiresACode() {
        assertThatThrownBy(() -> new InstitutionNode(2025, null, "x")).isInstanceOf(NullPointerException.class);
    }
}
