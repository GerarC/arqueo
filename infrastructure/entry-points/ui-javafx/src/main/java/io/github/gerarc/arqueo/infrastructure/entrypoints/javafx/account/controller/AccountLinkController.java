package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller;

import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter.LinkPreviousAccountPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.LinkUpdatedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.stage.Window;

/**
 * The "Link previous account" dialog: offers "None" and the other accounts of the same kind, hands the choice to the
 * presenter and reports a failure in words.
 */
public final class AccountLinkController implements LinkPreviousAccountPresenter.View {

    /** One entry of the choice box: the text shown and the account it stands for (empty for "None"). */
    private record Choice(String text, Optional<UUID> accountId) {

        @Override
        public String toString() {
            return text;
        }
    }

    private final Messages messages;
    private final CodeMessages codes;
    private final LinkPreviousAccountPresenter presenter;
    private final Supplier<List<AccountNode>> accounts;
    private final Supplier<Window> owner;
    private final Runnable onChanged;

    public AccountLinkController(Messages messages, LinkPreviousAccountPresenter presenter,
            Supplier<List<AccountNode>> accounts, Supplier<Window> owner, Runnable onChanged) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.presenter = presenter;
        this.accounts = accounts;
        this.owner = owner;
        this.onChanged = onChanged;
    }

    public void start() {
        presenter.attach(this);
    }

    /** Opens the dialog for an account; "None" removes the link. */
    public void link(AccountNode account) {
        Choice none = new Choice(messages.get("link.dialog.none"), Optional.empty());
        List<Choice> choices = new ArrayList<>();
        choices.add(none);
        accounts.get().stream()
                .filter(other -> !other.accountId().equals(account.accountId()) && other.kind() == account.kind())
                .map(other -> new Choice(other.label(), Optional.of(other.accountId())))
                .forEach(choices::add);
        Choice initial = account.previousAccountId()
                .flatMap(id -> choices.stream().filter(choice -> choice.accountId().equals(Optional.of(id))).findFirst())
                .orElse(none);
        ChoiceDialog<Choice> dialog = new ChoiceDialog<>(initial, choices);
        dialog.initOwner(owner.get());
        dialog.setTitle(messages.get("link.dialog.title"));
        dialog.setHeaderText(messages.get("link.dialog.header", account.tooltip()));
        dialog.setContentText(messages.get("link.dialog.label"));
        DialogFrame.undecorate(dialog);
        dialog.showAndWait().ifPresent(choice -> presenter.link(account.accountId(), choice.accountId()));
    }

    @Override
    public void linkUpdated(LinkUpdatedVm updated) {
        onChanged.run();
    }

    @Override
    public void linkFailed(ErrorVm error) {
        Alert alert = new Alert(Alert.AlertType.ERROR, codes.describe(error.code(), error.params()), ButtonType.OK);
        alert.initOwner(owner.get());
        alert.setTitle(messages.get("link.error.title"));
        alert.setHeaderText(null);
        DialogFrame.undecorate(alert);
        alert.showAndWait();
    }
}
