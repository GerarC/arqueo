package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.utils.constants.MovementsControllerConstants.TABLE_MIN_HEIGHT;
import javafx.scene.control.ScrollPane;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.component.MovementsFilterBar;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.component.MovementsTable;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementRowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;


/**
 * The movements table with its direction (and account) filter; the date range and the text come from the global
 * filter of the top bar. It serves two screens: one account of a year, and (with the account
 * column and the account filter) all accounts of a year. The logic lives in the {@link QueryMovementsPresenter}.
 */
public final class MovementsController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final MovementRowMapper mapper;
    private final QueryMovementsPresenter presenter;

    private final MovementsFilterBar filters;
    private final MovementsTable table;
    private final VBox notice = new VBox(S);
    private final Label count = new Label();
    /** What the kept movements add up to, one line per currency. */
    private final VBox totals = new VBox(2);
    private final VBox root = new VBox(S);
    private CompletableFuture<Void> expected;

    private final ScrollPane scroll;

    public MovementsController(Messages messages, DisplayFormats formats, EnumLabels labels,
            MovementRowMapper mapper, QueryMovementsPresenter presenter, boolean combined) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        filters = new MovementsFilterBar(messages, labels, presenter, combined);
        table = new MovementsTable(messages, formats, combined);
        count.getStyleClass().add("uk-muted");
        VBox.setVgrow(table.node(), Priority.ALWAYS);
        totals.getStyleClass().add("arqueo-movement-totals");
        root.getChildren().addAll(filters.node(), notice, totals, table.node(), count);
        // In a short window the filters leave the table a single row: the tab scrolls instead.
        table.node().setMinHeight(TABLE_MIN_HEIGHT);
        scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("uk-page-scroll");
    }

    public Region root() {
        return scroll;
    }

    /** Connects to the presenter and shows its state (last answer and filters) again. */
    public void start() {
        filters.restore(presenter.state().direction());
        presenter.attach(this, mapper);
    }

    /** Starts on a year (and an account for the single-account screen) with no local filters. */
    public void open(int year, Optional<UUID> account) {
        filters.reset();
        presenter.open(year, account);
    }

    /** Starts on a year limited to the accounts of one institution, with no local filters. */
    public void openInstitution(int year, Set<UUID> accountIds) {
        filters.reset();
        presenter.openInstitution(year, accountIds);
    }

    /** The accounts of the account filter (combined screen only). */
    public void setAccountChoices(List<AccountRef> accounts) {
        presenter.setAccounts(accounts);
        filters.setAccounts(accounts, presenter.state().accountId());
    }

    /** What happens when the user presses the export button (the window asks for the file and exports). */
    public void setOnExport(Runnable handler) {
        filters.setOnExport(handler);
    }

    /** Chooses the first row, as a click would (developer screenshots use it to open the inspector). */
    public void selectFirstRow() {
        table.node().tableView().getSelectionModel().selectFirst();
    }

    /** What happens when the user chooses a row (the window opens the inspector on it). */
    public void setOnRowChosen(java.util.function.Consumer<MovementRowVm> handler) {
        table.node().selectedProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null) {
                handler.accept(chosen);
            }
        });
    }

    /** Chooses the direction filter from outside (a click on a chart of the summary); the table queries again. */
    public void applyDirection(MovementDirection chosen) {
        filters.select(chosen);
    }

    /** A future that completes with the next answer of the presenter (used by the startup check). */
    public CompletableFuture<Void> expectResult() {
        expected = new CompletableFuture<>();
        return expected;
    }

    // ------------------------------------------------------------------------------------ view

    @Override
    public void showLoading() {
        count.setText(messages.get("app.loading"));
    }

    @Override
    public void showMovements(MovementsVm movements) {
        table.node().setItems(movements.rows());
        count.setText(movements.rowCountText());
        totals.getChildren().setAll(movements.totalLines().stream().map(line -> {
            Label label = new MutedLabel(line, true);
            return label;
        }).toList());
        notice.getChildren().clear();
        if (movements.truncated()) {
            notice.getChildren().add(new Banner(Tone.INFO, messages.get("movements.truncated")));
        }
        complete(null);
    }

    @Override
    public void showError(ErrorVm error) {
        table.node().setItems(List.of());
        count.setText("");
        String text = codes.describe(error.code(), error.params());
        notice.getChildren().setAll(new Banner(Tone.DANGER, messages.get("movements.loadError", text)));
        complete(new IllegalStateException(text));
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
