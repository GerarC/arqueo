package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AccountLabelMapperTest {

    private final Messages messages = new Messages(SupportedLanguage.ENGLISH);
    private final EnumLabels labels = new EnumLabels(messages);
    private final AccountLabelMapper mapper = new AccountLabelMapper(messages, labels);
    private final Account account = Account.identify(new Institution("nu"), AccountKind.CREDIT_CARD,
            "7000800090001234");

    @Test
    void aliasIsTheLabelWhenThereIsOne() {
        assertThat(mapper.label(Optional.of("Groceries card"), account)).isEqualTo("Groceries card");
    }

    @Test
    void withoutAliasTheLabelIsTheInstitutionKindAndLastDigits() {
        assertThat(mapper.label(Optional.empty(), account)).isEqualTo(labels.account(account));
        assertThat(mapper.label(Optional.empty(), account)).endsWith("****1234");
    }

    @Test
    void blankAliasIsTreatedAsNoAlias() {
        assertThat(mapper.label(Optional.of("   "), account)).isEqualTo(labels.account(account));
        assertThat(mapper.tooltip(Optional.of(""), account)).isEqualTo(labels.account(account));
    }

    @Test
    void tooltipAddsTheDescriptorAfterTheAlias() {
        assertThat(mapper.tooltip(Optional.of("Groceries card"), account))
                .isEqualTo(messages.get("account.label.withDetail", "Groceries card", labels.account(account)));
    }

    @Test
    void tooltipWithoutAliasIsTheDescriptorAlone() {
        assertThat(mapper.tooltip(Optional.empty(), account)).isEqualTo(labels.account(account));
    }

    @Test
    void refBundlesIdLabelAndTooltip() {
        UUID id = UUID.fromString("00000000-0000-4000-8000-000000000042");

        AccountRef ref = mapper.ref(id, Optional.of("Groceries card"), account);

        assertThat(ref.accountId()).isEqualTo(id);
        assertThat(ref.label()).isEqualTo("Groceries card");
        assertThat(ref.tooltip()).contains("Groceries card").contains("****1234");
    }

    @Test
    void refFromSummaryUsesTheSummaryAccountAndAlias() {
        UUID id = UUID.fromString("00000000-0000-4000-8000-000000000043");

        AccountRef ref = mapper.ref(new AccountSummary(id, account, Optional.empty()));

        assertThat(ref.accountId()).isEqualTo(id);
        assertThat(ref.label()).isEqualTo(labels.account(account));
    }
}
