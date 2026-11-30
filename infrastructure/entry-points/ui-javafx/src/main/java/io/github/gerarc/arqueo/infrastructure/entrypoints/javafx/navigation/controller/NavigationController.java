package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.mapper.NavigationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionGroup;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.ListYearsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.NavNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.organism.GenericTree;
import io.github.gerarc.arqueo.uikit.component.organism.model.RowContent;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** The tree on the left: years newest first, institutions inside each year, accounts inside each institution. */
public final class NavigationController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final NavigationMapper mapper;
    private final ListYearsPresenter presenter;
    private final SelectionState selection;
    private final Consumer<NavNode> onSelected;
    private final Consumer<AccountNode> onRename;
    private final Consumer<NavigationVm> onLoaded;

    private final GenericTree<NavNode> tree;
    private final VBox root = new VBox();
    private final CompletableFuture<Void> loaded = new CompletableFuture<>();
    private NavigationVm current;
    private boolean shownBefore;

    public NavigationController(Messages messages, NavigationMapper mapper, ListYearsPresenter presenter,
            SelectionState selection, Consumer<NavNode> onSelected, Consumer<AccountNode> onRename,
            Consumer<NavigationVm> onLoaded) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        this.selection = selection;
        this.onSelected = onSelected;
        this.onRename = onRename;
        this.onLoaded = onLoaded;

        tree = new GenericTree<NavNode>(NavigationController::text, null)
                .rowContent(this::rowOf)
                .rowAction(this::renameButton)
                .decorate(this::decorate);
        tree.selectedProperty().addListener((observable, previous, node) -> {
            if (node != null) {
                selection.select(node);
                onSelected.accept(node);
            }
        });
        VBox.setVgrow(tree, Priority.ALWAYS);
        root.getChildren().add(tree);
    }

    public Region root() {
        return root;
    }

    /** Connects to the presenter; shows its last answer again, if there is one. */
    public void start() {
        presenter.attach(this, mapper);
    }

    public void load() {
        presenter.load();
    }

    /** Completes when the first answer arrived (exceptionally when it was an error). */
    public CompletableFuture<Void> loaded() {
        return loaded;
    }

    /** Selects a year or an account; does nothing when it is not in the tree. */
    public void select(NavNode node) {
        tree.select(node);
    }

    /** The first year of the tree, when there is one. */
    public Optional<YearNode> firstYear() {
        return current == null || current.isEmpty() ? Optional.empty()
                : Optional.of(current.years().get(0).year());
    }

    /** The first institution of the given year, when there is one. */
    public Optional<InstitutionNode> firstInstitution(int year) {
        return institutionsOf(year).stream().map(InstitutionGroup::institution).findFirst();
    }

    /** The first account of the given institution of a year, when there is one. */
    public Optional<AccountNode> firstAccount(int year, String institutionCode) {
        return accountsOf(year, institutionCode).stream().findFirst();
    }

    /** The accounts of a year, as the screens name them. */
    public List<AccountNode> accountsOf(int year) {
        return institutionsOf(year).stream().flatMap(group -> group.accounts().stream()).toList();
    }

    /** Every account of every year, once each (the newest year's node wins), as the screens name them. */
    public List<AccountNode> allAccounts() {
        if (current == null) {
            return List.of();
        }
        java.util.Map<UUID, AccountNode> byId = new java.util.LinkedHashMap<>();
        current.years().forEach(group -> group.accounts().forEach(node -> byId.putIfAbsent(node.accountId(), node)));
        return List.copyOf(byId.values());
    }

    /** The accounts of one institution of a year. */
    public List<AccountNode> accountsOf(int year, String institutionCode) {
        return institutionsOf(year).stream()
                .filter(group -> group.institution().institutionCode().equals(institutionCode))
                .flatMap(group -> group.accounts().stream())
                .toList();
    }

    private List<InstitutionGroup> institutionsOf(int year) {
        return current == null ? List.of() : current.years().stream()
                .filter(group -> group.year().year() == year)
                .flatMap(group -> group.institutions().stream())
                .toList();
    }

    // ------------------------------------------------------------------------------------ view

    @Override
    public void showNavigation(NavigationVm navigation) {
        // What the user had opened is kept; the first time, the newest year and its institutions are opened.
        Set<NavNode> expanded = shownBefore ? tree.expandedValues() : Set.of();
        current = navigation;
        if (navigation.isEmpty()) {
            root.getChildren().setAll(new EmptyState(messages.get("nav.empty"), messages.get("nav.empty.hint")));
        } else {
            List<io.github.gerarc.arqueo.uikit.component.organism.model.Node<NavNode>> roots = new ArrayList<>();
            navigation.years().forEach(group -> roots.add(new io.github.gerarc.arqueo.uikit.component.organism.model.Node<>(group.year(),
                    group.institutions().stream().map(this::institutionNode).toList())));
            tree.setRoots(roots);
            int newestYear = navigation.years().get(0).year().year();
            tree.expandWhere(node -> shownBefore ? expanded.contains(node)
                    : node.year() == newestYear && !(node instanceof AccountNode));
            shownBefore = true;
            root.getChildren().setAll(tree);
            NavNode remembered = selection.selected();
            if (remembered != null) {
                tree.select(remembered);
            }
        }
        onLoaded.accept(navigation);
        loaded.complete(null);
    }

    @Override
    public void showError(ErrorVm error) {
        String text = codes.describe(error.code(), error.params());
        root.getChildren().setAll(new Banner(Tone.DANGER, messages.get("nav.loadError", text)));
        loaded.completeExceptionally(new IllegalStateException(text));
    }

    // ----------------------------------------------------------------------------------- build

    private io.github.gerarc.arqueo.uikit.component.organism.model.Node<NavNode> institutionNode(InstitutionGroup group) {
        return new io.github.gerarc.arqueo.uikit.component.organism.model.Node<>(group.institution(),
                group.accounts().stream().<io.github.gerarc.arqueo.uikit.component.organism.model.Node<NavNode>>map(io.github.gerarc.arqueo.uikit.component.organism.model.Node::leaf).toList());
    }

    private static String text(NavNode node) {
        return switch (node) {
            case YearNode year -> String.valueOf(year.year());
            case InstitutionNode institution -> institution.label();
            case AccountNode account -> account.label();
        };
    }

    /** The row texts the mapper prepared; a plain label if the node is not in the model (cannot normally happen). */
    private RowContent rowOf(NavNode node) {
        RowContent row = current == null ? null : current.rows().get(node);
        return row != null ? row : new RowContent(text(node), null, null, null, null);
    }

    /** Accounts get a tooltip and a context menu with the rename action. */
    private void decorate(javafx.scene.control.TreeCell<NavNode> cell, NavNode node) {
        if (!(node instanceof AccountNode account)) {
            return;
        }
        cell.setTooltip(new Tooltip(account.tooltip()));
        MenuItem rename = new MenuItem(messages.get("alias.action.rename"));
        rename.setOnAction(event -> onRename.accept(account));
        cell.setContextMenu(new ContextMenu(rename));
    }

    /** A small rename button at the right of an account row; the tree shows it only on hover or selection. */
    private Node renameButton(NavNode node) {
        if (!(node instanceof AccountNode account)) {
            return null;
        }
        Button button = new Button(messages.get("alias.action.renameShort"));
        button.getStyleClass().add("uk-icon-button");
        button.setTooltip(new Tooltip(messages.get("alias.action.rename")));
        button.setOnAction(event -> onRename.accept(account));
        return button;
    }

    /** Used by the startup check and by the overview to select an account whose texts are not at hand. */
    public static AccountNode accountKey(int year, UUID accountId) {
        return new AccountNode(year, accountId, "", "", Optional.empty(), Optional.empty(), AccountKind.SAVINGS);
    }
}
