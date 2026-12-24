package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.component.AccountFiguresLine;
import io.github.gerarc.arqueo.uikit.component.molecule.TabbedPane;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.component.AccountHeader;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.controller.BalanceChartController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.controller.DocumentsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.MovementsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.utils.constants.AccountViewControllerConstants.CHART_TAB;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.L;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.utils.constants.AccountViewControllerConstants.DOCUMENTS_TAB;

/**
 * What the centre shows for one account of a year: its name, rename and link buttons, the previous account line and the tabs Movements, Documents and
 * Balance chart. Movements load with the account; Documents and Balance chart load when their tab is selected (and
 * again only when the account or year changed, or after an import).
 */
public final class AccountViewController {

    private final Messages messages;
    private final MovementsController movements;
    private final DocumentsController documents;
    private final BalanceChartController balance;
    private final AccountHeader header;
    private final AccountFiguresLine figures;
    private final TabbedPane tabs = new TabbedPane();
    private final VBox root = new VBox(S);
    private AccountNode current;
    private AccountNode documentsLoaded;
    private AccountNode balanceLoaded;
    private boolean documentsStale;
    private boolean balanceStale;

    public AccountViewController(Messages messages, MovementsController movements, DocumentsController documents,
            BalanceChartController balance, SelectionState selection, Consumer<AccountNode> onRename,
            Consumer<AccountNode> onLink, Function<UUID, Optional<String>> previousLabel, AccountFiguresLine figures) {
        this.figures = figures;
        this.messages = messages;
        this.movements = movements;
        this.documents = documents;
        this.balance = balance;
        this.header = new AccountHeader(messages, onRename, onLink, previousLabel);

        tabs.tab(messages.get("tabs.account.movements"), movements.root());
        tabs.tab(messages.get("tabs.account.documents"), documents.root());
        tabs.tab(messages.get("tabs.account.balanceChart"), balance.root());
        tabs.getSelectionModel().select(Math.min(selection.accountTab(), tabs.getTabs().size() - 1));
        tabs.getSelectionModel().selectedIndexProperty().addListener((_, _, index) -> {
            selection.accountTab(index.intValue());
            loadTab(index.intValue());
        });
        VBox.setVgrow(tabs, Priority.ALWAYS);
        root.setPadding(new Insets(0, L, S, L));
        root.getChildren().addAll(header.node(), figures.node(), tabs);
    }

    public Region root() {
        return root;
    }

    /** Brings the movements tab to the front. */
    public void showMovementsTab() {
        tabs.getSelectionModel().select(0);
    }

    /** Shows an account of a year: queries its movements with no filters and loads the tab on screen. */
    public void show(AccountNode account) {
        label(account);
        figures.show(account.accountId(), account.year());
        movements.open(account.year(), Optional.of(account.accountId()));
        loadTab(tabs.getSelectionModel().getSelectedIndex());
    }

    /** Updates the names shown (after a rename or a language change) without touching the data. */
    public void label(AccountNode account) {
        this.current = account;
        header.label(account);
        balance.relabel(account.label());
    }

    /** After an import: the tab on screen loads again, the other one the next time it is selected. */
    public void reload() {
        documentsStale = true;
        balanceStale = true;
        loadTab(tabs.getSelectionModel().getSelectedIndex());
    }

    // ------------------------------------------------------------------------ startup check

    /** Selects the Documents tab, loads it and completes with its answer. */
    public java.util.concurrent.CompletableFuture<Void> checkDocuments() {
        return checkTab(DOCUMENTS_TAB, documents.expectResult());
    }

    /** Selects the Balance chart tab, loads it and completes with its answer. */
    public java.util.concurrent.CompletableFuture<Void> checkBalance() {
        return checkTab(CHART_TAB, balance.expectResult());
    }

    private java.util.concurrent.CompletableFuture<Void> checkTab(int index,
            java.util.concurrent.CompletableFuture<Void> answered) {
        int prev = tabs.getSelectionModel().getSelectedIndex();
        // Reload even when the answer is already there, so the check always waits for a real answer.
        if (index == DOCUMENTS_TAB) {
            documentsStale = true;
        } else {
            balanceStale = true;
        }
        if (prev == index) {
            loadTab(index);
        } else {
            tabs.getSelectionModel().select(index);
        }
        return answered.whenComplete((ignored, _) -> tabs.getSelectionModel().select(prev));
    }

    // ---------------------------------------------------------------------------------- tabs

    private void loadTab(int index) {
        if (current == null) {
            return;
        }
        AccountNode account = current;
        if (index == DOCUMENTS_TAB) {
            if (!account.equals(documentsLoaded)) {
                documents.load(account.accountId(), account.year());
                documentsLoaded = account;
            } else if (documentsStale) {
                documents.refresh();
            }
            documentsStale = false;
        } else if (index == CHART_TAB) {
            if (!account.equals(balanceLoaded)) {
                balance.load(account.accountId(), account.label(), account.year());
                balanceLoaded = account;
            } else if (balanceStale) {
                balance.refresh();
            }
            balanceStale = false;
        }
    }
}
