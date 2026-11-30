package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.utils.constants.AccountViewControllerConstants.CHART_TAB;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.utils.constants.AccountViewControllerConstants.DOCUMENTS_TAB;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.controller.BalanceChartController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.controller.DocumentsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.MovementsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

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
    private final Label title = new Label();
    private final Label technical = new Label();
    private final Label previous = new Label();
    private final Function<UUID, Optional<String>> previousLabel;
    private final Tooltip titleTip = new Tooltip();
    private final TabPane tabs = new TabPane();
    private final VBox root = new VBox(8);
    private AccountNode current;
    private AccountNode documentsLoaded;
    private AccountNode balanceLoaded;
    private boolean documentsStale;
    private boolean balanceStale;

    public AccountViewController(Messages messages, MovementsController movements, DocumentsController documents,
            BalanceChartController balance, SelectionState selection, Consumer<AccountNode> onRename,
            Consumer<AccountNode> onLink, Function<UUID, Optional<String>> previousLabel) {
        this.messages = messages;
        this.movements = movements;
        this.documents = documents;
        this.balance = balance;
        this.previousLabel = previousLabel;

        title.getStyleClass().add("uk-section-title");
        title.setTooltip(titleTip);
        technical.getStyleClass().add("uk-muted");
        technical.setManaged(false);
        technical.setVisible(false);
        Button rename = new Button(messages.get("alias.action.rename"));
        rename.setOnAction(_ -> {
            if (current != null) {
                onRename.accept(current);
            }
        });
        Button link = new Button(messages.get("link.action.link"));
        link.setOnAction(_ -> {
            if (current != null) {
                onLink.accept(current);
            }
        });
        previous.getStyleClass().add("uk-muted");
        previous.setManaged(false);
        previous.setVisible(false);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, title, technical, spacer, link, rename);
        header.setAlignment(Pos.CENTER_LEFT);

        Tab movementsTab = new Tab(messages.get("tabs.account.movements"), padded(movements.root()));
        Tab documentsTab = new Tab(messages.get("tabs.account.documents"), padded(documents.root()));
        Tab chartTab = new Tab(messages.get("tabs.account.balanceChart"), padded(balance.root()));
        tabs.getTabs().addAll(movementsTab, documentsTab, chartTab);
        tabs.getTabs().forEach(tab -> tab.setClosable(false));
        tabs.getSelectionModel().select(Math.min(selection.accountTab(), tabs.getTabs().size() - 1));
        tabs.getSelectionModel().selectedIndexProperty().addListener((_, _, index) -> {
            selection.accountTab(index.intValue());
            loadTab(index.intValue());
        });
        VBox.setVgrow(tabs, Priority.ALWAYS);
        root.setPadding(new Insets(0, 16, 8, 16));
        root.getChildren().addAll(header, previous, tabs);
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
        movements.open(account.year(), Optional.of(account.accountId()));
        loadTab(tabs.getSelectionModel().getSelectedIndex());
    }

    /** Updates the names shown (after a rename or a language change) without touching the data. */
    public void label(AccountNode account) {
        this.current = account;
        title.setText(messages.get("account.view.title", account.label(), String.valueOf(account.year())));
        titleTip.setText(account.tooltip());
        String detail = technicalText(account);
        technical.setText(detail);
        technical.setManaged(!detail.isEmpty());
        technical.setVisible(!detail.isEmpty());
        String previousText = account.previousAccountId().flatMap(previousLabel)
                .map(text -> messages.get("link.view.previous", text)).orElse("");
        previous.setText(previousText);
        previous.setManaged(!previousText.isEmpty());
        previous.setVisible(!previousText.isEmpty());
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

    /** The technical name of an aliased account (the tooltip is "alias (technical)"); empty without an alias. */
    private static String technicalText(AccountNode account) {
        if (account.alias().filter(alias -> !alias.isBlank()).isEmpty()) {
            return "";
        }
        String tooltip = account.tooltip();
        String alias = account.alias().get();
        if (!tooltip.startsWith(alias)) {
            return tooltip;
        }
        String rest = tooltip.substring(alias.length()).strip();
        if (rest.startsWith("(") && rest.endsWith(")")) {
            rest = rest.substring(1, rest.length() - 1);
        }
        return rest;
    }

    private static Region padded(Region content) {
        content.setPadding(new Insets(12, 0, 0, 0));
        return content;
    }
}
