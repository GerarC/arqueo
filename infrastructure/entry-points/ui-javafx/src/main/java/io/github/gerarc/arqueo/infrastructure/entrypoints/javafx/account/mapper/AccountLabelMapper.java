package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;

import java.util.Optional;

/**
 * The one place that decides how an account is named on screen: its alias when it has one, otherwise
 * {@code institution kind ****last4}. The tooltip adds the descriptor after the alias.
 */
public final class AccountLabelMapper {

    private final Messages messages;
    private final EnumLabels labels;

    public AccountLabelMapper(Messages messages, EnumLabels labels) {
        this.messages = messages;
        this.labels = labels;
    }

    public String label(Optional<String> alias, Account account) {
        return alias.filter(text -> !text.isBlank()).orElseGet(() -> labels.account(account));
    }

    /**
     * The alias proposed for an account that has none: {@code [Bancol] Savings}, or with the last digits for the
     * products that come in several ({@code [Bancol] Credit card *1234}). The statements do not print the card brand.
     */
    public String suggestedAlias(Account account) {
        String code = account.institution().code();
        String institution = messages.find("institution.short." + code).orElseGet(() -> labels.institution(code));
        String key = switch (account.kind()) {
            case SAVINGS -> "alias.suggested.savings";
            case CREDIT_CARD -> "alias.suggested.creditCard";
            case INVESTMENT_FUND -> "alias.suggested.fund";
            case BROKERAGE -> "alias.suggested.brokerage";
        };
        return messages.get(key, institution, account.last4());
    }

    public String tooltip(Optional<String> alias, Account account) {
        return alias.filter(text -> !text.isBlank())
                .map(text -> messages.get("account.label.withDetail", text, labels.account(account)))
                .orElseGet(() -> labels.account(account));
    }

    public AccountRef ref(java.util.UUID accountId, Optional<String> alias, Account account) {
        return new AccountRef(accountId, label(alias, account), tooltip(alias, account));
    }

    public AccountRef ref(AccountSummary summary) {
        return ref(summary.accountId(), summary.alias(), summary.account());
    }
}
