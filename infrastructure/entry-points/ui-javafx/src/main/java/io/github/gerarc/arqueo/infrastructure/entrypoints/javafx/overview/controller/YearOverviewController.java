package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.utils.constants.YearOverviewControllerConstants.CARD_MIN_WIDTH;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.MovementsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.mapper.YearOverviewMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.presenter.GetYearOverviewPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.AccountCardVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.BadgeVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.RejectedGroupVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.YearOverviewVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * What the centre shows for a year: a tab with one card per account (and the documents not imported) and a tab
 * with the movements of all the accounts of the year.
 */
public final class YearOverviewController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final YearOverviewMapper mapper;
    private final GetYearOverviewPresenter presenter;
    private final MovementsController combined;
    private final SelectionState selection;
    private final BiConsumer<Integer, UUID> onOpenAccount;

    private final Label title = new Label();

    private final VBox summary = new VBox(12);
    private final TabPane tabs = new TabPane();
    private final VBox root = new VBox(8);
    private CompletableFuture<Void> expected;

    public YearOverviewController(Messages messages, YearOverviewMapper mapper, GetYearOverviewPresenter presenter,
            MovementsController combined, SelectionState selection, BiConsumer<Integer, UUID> onOpenAccount) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        this.combined = combined;
        this.selection = selection;
        this.onOpenAccount = onOpenAccount;

        title.getStyleClass().add("uk-section-title");
        summary.setPadding(new Insets(12, 4, 12, 4));
        ScrollPane scroll = new ScrollPane(summary);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("center-scroll");

        Tab summaryTab = new Tab(messages.get("tabs.year.summary"), scroll);
        Tab movementsTab = new Tab(messages.get("tabs.year.movements"), padded(combined.root()));
        summaryTab.setClosable(false);
        movementsTab.setClosable(false);
        tabs.getTabs().addAll(summaryTab, movementsTab);
        tabs.getSelectionModel().select(Math.min(selection.yearTab(), tabs.getTabs().size() - 1));
        tabs.getSelectionModel().selectedIndexProperty()
                .addListener((observable, previous, index) -> selection.yearTab(index.intValue()));
        VBox.setVgrow(tabs, Priority.ALWAYS);
        root.setPadding(new Insets(0, 16, 8, 16));
        root.getChildren().addAll(title, tabs);
    }

    public Region root() {
        return root;
    }

    /** Connects to the presenter and shows its last answer again. */
    public void showMovementsTab() {
        tabs.getSelectionModel().select(1);
    }

    public void start() {
        presenter.attach(this, mapper);
    }

    /** Shows a year: loads its overview and the movements of all its accounts. */
    public void show(int year) {
        title.setText(messages.get("overview.year.title", String.valueOf(year)));
        presenter.load(year);
        combined.open(year, Optional.empty());
    }

    /**
     * Shows a year limited to one institution: its account cards and the movements of its accounts only.
     * The label is the institution name as the tree shows it.
     */
    public void show(int year, String institutionCode, String institutionLabel, Set<UUID> accountIds) {
        title.setText(messages.get("overview.entity.title", String.valueOf(year), institutionLabel));
        presenter.load(year, Optional.of(institutionCode));
        combined.openInstitution(year, accountIds);
    }

    /** Loads the shown year again (after a rename, for instance). */
    public void reload() {
        presenter.reload();
    }

    /** A future that completes when the overview and the combined table both have their next answer. */
    public CompletableFuture<Void> expectResult() {
        CompletableFuture<Void> own = new CompletableFuture<>();
        expected = own;
        return CompletableFuture.allOf(own, combined.expectResult());
    }

    // ------------------------------------------------------------------------------------ view

    @Override
    public void showLoading() {
        summary.getChildren().setAll(muted(messages.get("app.loading")));
    }

    @Override
    public void showYearOverview(YearOverviewVm overview) {
        title.setText(overview.title());
        summary.getChildren().clear();
        if (overview.isEmpty()) {
            summary.getChildren().add(new EmptyState(messages.get("overview.empty")));
        }
        if (!overview.cards().isEmpty()) {
            ResponsiveGrid grid = new ResponsiveGrid(CARD_MIN_WIDTH, 12);
            for (AccountCardVm card : overview.cards()) {
                grid.getChildren().add(card(overview.year(), card));
            }
            summary.getChildren().add(grid);
        }
        if (!overview.rejected().isEmpty()) {
            summary.getChildren().add(rejectedCard(overview.rejected()));
        }
        complete(null);
    }

    @Override
    public void showError(ErrorVm error) {
        String text = codes.describe(error.code(), error.params());
        summary.getChildren().setAll(new Banner(Tone.DANGER, messages.get("overview.loadError", text)));
        complete(new IllegalStateException(text));
    }

    // ----------------------------------------------------------------------------------- build

    private Node card(int year, AccountCardVm vm) {
        VBox body = new VBox(6);
        body.getChildren().add(subtitle(vm.statementCount()));
        FlowPane badges = new FlowPane(8, 6);
        for (BadgeVm badge : vm.statementBadges()) {
            badges.getChildren().add(new Badge(badge.text(), badge.tone()));
        }
        body.getChildren().add(badges);

        body.getChildren().add(subtitle(messages.get("overview.account.covered")));
        vm.covered().forEach(range -> body.getChildren().add(new Label(range)));

        body.getChildren().add(subtitle(messages.get("overview.account.gaps")));
        if (vm.gaps().isEmpty()) {
            body.getChildren().add(muted(messages.get("overview.account.noGaps")));
        }
        vm.gaps().forEach(gap -> body.getChildren().add(warning(gap)));

        body.getChildren().add(subtitle(messages.get("overview.account.balanceBreaks")));
        if (vm.balanceBreaks().isEmpty()) {
            body.getChildren().add(muted(messages.get("overview.account.noBalanceBreaks")));
        }
        vm.balanceBreaks().forEach(item -> body.getChildren().add(warning(item)));

        vm.yearEndWarning().ifPresent(text -> body.getChildren().add(new Banner(Tone.WARNING, text)));

        Button open = new Button(messages.get("overview.account.openMovements"));
        open.setOnAction(event -> onOpenAccount.accept(year, vm.accountId()));
        body.getChildren().add(new HBox(open));

        Card card = new Card(vm.title(), body);
        if (!vm.tooltip().equals(vm.title())) {
            Tooltip.install(card, new Tooltip(vm.tooltip()));
        }
        return card;
    }

    private Node rejectedCard(java.util.List<RejectedGroupVm> groups) {
        VBox body = new VBox(6);
        for (RejectedGroupVm group : groups) {
            Label reason = new Label(group.reason());
            reason.setWrapText(true);
            body.getChildren().add(new HBox(8, new Badge(group.status().text(), group.status().tone()), reason,
                    muted(group.countText())));
        }
        return new Card(messages.get("overview.rejected.title"), body);
    }

    private static Node padded(Region content) {
        content.setPadding(new Insets(12, 0, 0, 0));
        return content;
    }

    private static Label subtitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("uk-subtitle");
        return label;
    }

    private static Label muted(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("uk-muted");
        return label;
    }

    private static Label warning(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("uk-text-warning");
        label.setWrapText(true);
        return label;
    }

    private void complete(Throwable error) {
        CompletableFuture<Void> waiting = expected;
        if (waiting != null) {
            expected = null;
            if (error == null) {
                waiting.complete(null);
            } else {
                waiting.completeExceptionally(error);
            }
        }
    }
}
