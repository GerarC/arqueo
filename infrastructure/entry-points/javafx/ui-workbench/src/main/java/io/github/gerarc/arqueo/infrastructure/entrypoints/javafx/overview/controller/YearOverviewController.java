package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.controller;

import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.MovementsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.controller.component.YearOverviewView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.mapper.YearOverviewMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.presenter.GetYearOverviewPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.YearOverviewVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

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
    private final YearOverviewView content;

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
        this.content = new YearOverviewView(messages, onOpenAccount);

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
        root.setPadding(new Insets(12, 16, 8, 16));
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
        title.setText(messages.get("overview.year.title", name(year)));
        presenter.load(year);
        combined.open(year, Optional.empty());
    }

    /**
     * Shows a year limited to one institution: its account cards and the movements of its accounts only.
     * The label is the institution name as the tree shows it.
     */
    public void show(int year, String institutionCode, String institutionLabel, Set<UUID> accountIds) {
        title.setText(messages.get("overview.entity.title", name(year), institutionLabel));
        presenter.load(year, Optional.of(institutionCode));
        combined.openInstitution(year, accountIds);
    }

    private String name(int year) {
        return year == ALL_YEARS ? messages.get("nav.all") : String.valueOf(year);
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
        Label loading = new MutedLabel(messages.get("app.loading"));
        summary.getChildren().setAll(loading);
    }

    @Override
    public void showYearOverview(YearOverviewVm overview) {
        title.setText(overview.title());
        summary.getChildren().setAll(content.content(overview));
        complete(null);
    }

    @Override
    public void showError(ErrorVm error) {
        String text = codes.describe(error.code(), error.params());
        summary.getChildren().setAll(new Banner(Tone.DANGER, messages.get("overview.loadError", text)));
        complete(new IllegalStateException(text));
    }

    private static Region padded(Region content) {
        content.setPadding(new Insets(12, 0, 0, 0));
        return content;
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
