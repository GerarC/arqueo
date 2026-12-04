package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.mapper.NavigationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.ListYearsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.organism.GenericTree;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.component.NavigationLookup;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.component.NavigationRows;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.component.NavigationTreeBuilder;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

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
    private final NavigationLookup lookup = new NavigationLookup();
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

        NavigationRows rows = new NavigationRows(messages, onRename, () -> lookup);
        tree = new GenericTree<NavNode>(NavigationRows::text, null)
                .rowContent(rows::rowOf)
                .rowAction(rows::renameButton)
                .decorate(rows::decorate);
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
        return lookup.firstYear();
    }

    /** The first institution of the given year, when there is one. */
    public Optional<InstitutionNode> firstInstitution(int year) {
        return lookup.firstInstitution(year);
    }

    /** The first account of the given institution of a year, when there is one. */
    public Optional<AccountNode> firstAccount(int year, String institutionCode) {
        return lookup.accountsOf(year, institutionCode).stream().findFirst();
    }

    /** The accounts of a year, as the screens name them. */
    public List<AccountNode> accountsOf(int year) {
        return lookup.accountsOf(year);
    }

    /** Every account of every year, once each (the newest year's node wins), as the screens name them. */
    public List<AccountNode> allAccounts() {
        return lookup.allAccounts();
    }

    /** The accounts of one institution of a year. */
    public List<AccountNode> accountsOf(int year, String institutionCode) {
        return lookup.accountsOf(year, institutionCode);
    }

    // ------------------------------------------------------------------------------------ view

    @Override
    public void showNavigation(NavigationVm navigation) {
        // What the user had opened is kept; the first time, the newest year and its institutions are opened.
        Set<NavNode> expanded = shownBefore ? tree.expandedValues() : Set.of();
        lookup.update(navigation);
        if (navigation.isEmpty()) {
            root.getChildren().setAll(new EmptyState(messages.get("nav.empty"), messages.get("nav.empty.hint")));
        } else {
            tree.setRoots(NavigationTreeBuilder.roots(navigation));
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

    /** Used by the startup check and by the overview to select an account whose texts are not at hand. */
    public static AccountNode accountKey(int year, UUID accountId) {
        return new AccountNode(year, accountId, "", "", Optional.empty(), Optional.empty(), AccountKind.SAVINGS);
    }
}
