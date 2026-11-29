package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller;

import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter.UpdateAccountAliasPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AliasUpdatedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.organism.TextPromptDialog;
import java.util.function.Supplier;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/** The "Rename account" dialog: asks for the alias, hands it to the presenter and reports a failure in words. */
public final class AccountAliasController implements UpdateAccountAliasPresenter.View {

    /** Same limit the use case enforces; the dialog stops typing at it so the error is rarely seen. */
    private static final int MAX_ALIAS_LENGTH = 60;

    private final Messages messages;
    private final CodeMessages codes;
    private final UpdateAccountAliasPresenter presenter;
    private final AccountLabelMapper labelMapper;
    private final Supplier<Window> owner;
    private final Runnable onChanged;

    public AccountAliasController(Messages messages, UpdateAccountAliasPresenter presenter,
            AccountLabelMapper labelMapper, Supplier<Window> owner, Runnable onChanged) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.presenter = presenter;
        this.labelMapper = labelMapper;
        this.owner = owner;
        this.onChanged = onChanged;
    }

    public void start() {
        presenter.attach(this, labelMapper);
    }

    /** Opens the dialog for an account; an empty answer removes the alias. */
    public void rename(AccountNode account) {
        TextPromptDialog.Texts texts = new TextPromptDialog.Texts(
                messages.get("alias.dialog.title"),
                messages.get("alias.dialog.header", account.tooltip()),
                messages.get("alias.dialog.label"),
                messages.get("alias.dialog.ok"),
                messages.get("alias.dialog.cancel"));
        TextPromptDialog.show(owner.get(), texts, account.alias().orElse(""), MAX_ALIAS_LENGTH)
                .ifPresent(text -> presenter.rename(account.accountId(), text));
    }

    @Override
    public void aliasUpdated(AliasUpdatedVm updated) {
        onChanged.run();
    }

    @Override
    public void aliasFailed(ErrorVm error) {
        Alert alert = new Alert(Alert.AlertType.ERROR, codes.describe(error.code(), error.params()), ButtonType.OK);
        alert.initOwner(owner.get());
        alert.setTitle(messages.get("alias.error.title"));
        alert.setHeaderText(null);
        DialogFrame.undecorate(alert);
        alert.showAndWait();
    }
}
