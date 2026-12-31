package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.component;

import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.NavNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearNode;
import io.github.gerarc.arqueo.uikit.component.organism.model.RowContent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TreeCell;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** What a row of the navigation tree shows: its texts, and the tooltip, menu and button of an account. */
public final class NavigationRows {

    private final Messages messages;
    private final Consumer<AccountNode> onRename;
    private final Supplier<NavigationLookup> lookup;

    public NavigationRows(Messages messages, Consumer<AccountNode> onRename, Supplier<NavigationLookup> lookup) {
        this.messages = messages;
        this.onRename = onRename;
        this.lookup = lookup;
    }

    public static String text(NavNode node) {
        return switch (node) {
            case YearNode year -> year.year() == ALL_YEARS ? "*" : String.valueOf(year.year());
            case InstitutionNode institution -> institution.label();
            case AccountNode account -> account.label();
        };
    }

    /** The row texts the mapper prepared; a plain label if the node is not in the model (cannot normally happen). */
    public RowContent rowOf(NavNode node) {
        var current = lookup.get().current();
        RowContent row = current == null ? null : current.rows().get(node);
        return row != null ? row : new RowContent(text(node), null, null, null, null);
    }

    /** Accounts get a tooltip and a context menu with the rename action. */
    public void decorate(TreeCell<NavNode> cell, NavNode node) {
        if (!(node instanceof AccountNode account)) {
            return;
        }
        cell.setTooltip(new Tooltip(account.tooltip()));
        MenuItem rename = new MenuItem(messages.get("alias.action.rename"));
        rename.setOnAction(event -> onRename.accept(account));
        cell.setContextMenu(new ContextMenu(rename));
    }

    /** A small rename button at the right of an account row; the tree shows it only on hover or selection. */
    public Node renameButton(NavNode node) {
        if (!(node instanceof AccountNode account)) {
            return null;
        }
        Button button = new Button(messages.get("alias.action.renameShort"));
        button.getStyleClass().add("uk-icon-button");
        button.setTooltip(new Tooltip(messages.get("alias.action.rename")));
        button.setOnAction(event -> onRename.accept(account));
        return button;
    }
}
