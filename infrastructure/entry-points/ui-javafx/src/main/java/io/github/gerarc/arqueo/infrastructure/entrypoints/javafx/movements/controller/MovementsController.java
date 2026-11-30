package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.utils.constants.MovementsControllerConstants.ALL_ACCOUNTS;

import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementRowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.FilterState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.CopyableText;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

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
    private final boolean combined;

    private final SegmentedToggle<MovementDirection> direction;
    private final ComboBox<AccountRef> accountFilter = new ComboBox<>();
    private final VBox notice = new VBox(6);
    private final Label count = new Label();
    private final javafx.scene.control.Button export = new javafx.scene.control.Button();
    /** What the kept movements add up to, one line per currency. */
    private final VBox totals = new VBox(2);
    private final DataTable<MovementRowVm> table = new DataTable<>();
    private final VBox root = new VBox(8);
    private boolean restoring;
    private CompletableFuture<Void> expected;

    public MovementsController(Messages messages, DisplayFormats formats, EnumLabels labels,
            MovementRowMapper mapper, QueryMovementsPresenter presenter, boolean combined) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        this.combined = combined;

        direction = new SegmentedToggle<>(List.of(MovementDirection.values()), labels::direction);
        count.getStyleClass().add("uk-muted");

        FlowPane filterBar = new FlowPane(12, 8, direction);
        export.setText(messages.get("export.csv"));
        export.setTooltip(new Tooltip(messages.get("export.csv.tooltip")));
        if (combined) {
            accountFilter.setConverter(new StringConverter<>() {
                @Override
                public String toString(AccountRef ref) {
                    if (ref == null || ref == ALL_ACCOUNTS) {
                        return messages.get(presenter.scope().isEmpty()
                                ? "filters.account.all" : "filters.account.allOfEntity");
                    }
                    return ref.label();
                }

                @Override
                public AccountRef fromString(String text) {
                    return null;
                }
            });
            accountFilter.getItems().setAll(ALL_ACCOUNTS);
            accountFilter.setValue(ALL_ACCOUNTS);
            filterBar.getChildren().add(accountFilter);
        }
        filterBar.getChildren().add(export);
        buildTable(formats);
        VBox.setVgrow(table, Priority.ALWAYS);
        totals.getStyleClass().add("arqueo-movement-totals");
        root.getChildren().addAll(filterBar, notice, totals, table, count);
        wireFilters();
    }

    public Region root() {
        return root;
    }

    /** Connects to the presenter and shows its state (last answer and filters) again. */
    public void start() {
        restoreFilters(presenter.state());
        presenter.attach(this, mapper);
    }

    /** Starts on a year (and an account for the single-account screen) with no local filters. */
    public void open(int year, Optional<UUID> account) {
        restoring = true;
        direction.setSelected(MovementDirection.ALL);
        accountFilter.setValue(ALL_ACCOUNTS);
        restoring = false;
        presenter.open(year, account);
    }

    /** Starts on a year limited to the accounts of one institution, with no local filters. */
    public void openInstitution(int year, Set<UUID> accountIds) {
        restoring = true;
        direction.setSelected(MovementDirection.ALL);
        accountFilter.setValue(ALL_ACCOUNTS);
        restoring = false;
        presenter.openInstitution(year, accountIds);
    }

    /** The accounts of the account filter (combined screen only). */
    public void setAccountChoices(List<AccountRef> accounts) {
        presenter.setAccounts(accounts);
        if (!combined) {
            return;
        }
        Optional<UUID> chosen = presenter.state().accountId();
        List<AccountRef> items = new ArrayList<>();
        items.add(ALL_ACCOUNTS);
        items.addAll(accounts);
        restoring = true;
        accountFilter.getItems().setAll(items);
        // Through null so the box shows its text again even when the chosen item is the same (the "all" text
        // depends on whether the table is limited to an institution).
        accountFilter.setValue(null);
        accountFilter.setValue(items.stream()
                .filter(ref -> chosen.isPresent() && chosen.get().equals(ref.accountId()))
                .findFirst().orElse(ALL_ACCOUNTS));
        restoring = false;
    }

    /** What happens when the user presses the export button (the window asks for the file and exports). */
    public void setOnExport(Runnable handler) {
        export.setOnAction(event -> handler.run());
    }

    /** What happens when the user chooses a row (the window opens the inspector on it). */
    public void setOnRowChosen(java.util.function.Consumer<MovementRowVm> handler) {
        table.selectedProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null) {
                handler.accept(chosen);
            }
        });
    }

    /** Chooses the direction filter from outside (a click on a chart of the summary); the table queries again. */
    public void applyDirection(MovementDirection chosen) {
        direction.setSelected(chosen);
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
        table.setItems(movements.rows());
        count.setText(movements.rowCountText());
        totals.getChildren().setAll(movements.totalLines().stream().map(line -> {
            Label label = new Label(line);
            label.getStyleClass().add("uk-muted");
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
        table.setItems(List.of());
        count.setText("");
        String text = codes.describe(error.code(), error.params());
        notice.getChildren().setAll(new Banner(Tone.DANGER, messages.get("movements.loadError", text)));
        complete(new IllegalStateException(text));
    }

    // ----------------------------------------------------------------------------------- build

    private void buildTable(DisplayFormats formats) {
        table.formattedColumn(messages.get("movements.column.date"), MovementRowVm::date, formats::date);
        if (combined) {
            table.column(messages.get("movements.column.account"), MovementRowVm::accountLabel);
        }
        table.column(messages.get("movements.column.description"), MovementRowVm::description)
                .column(messages.get("movements.column.type"), MovementRowVm::typeText)
                .column(messages.get("movements.column.category"), MovementRowVm::categoryText)
                .nodeColumn(messages.get("movements.column.amount"),
                        row -> new AmountLabel(row.amount(), ignored -> row.amountText()),
                        Comparator.comparing(MovementRowVm::amount), ColumnOption.RIGHT)
                .column(messages.get("movements.column.balance"), MovementRowVm::balanceText,
                        ColumnOption.RIGHT, ColumnOption.UNSORTABLE)
                .nodeColumn(messages.get("movements.column.flags"), this::flagsCell, null)
                .nodeColumn(messages.get("movements.column.source"), this::sourceCell, null)
                .placeholder(messages.get("movements.empty"), messages.get("movements.empty.hint"));
    }

    /** Badges for an internal transfer and for an anomaly (an unusually large amount for its kind). */
    private Node flagsCell(MovementRowVm row) {
        HBox flags = new HBox(4);
        if (row.internalTransfer()) {
            flags.getChildren().add(new Badge(messages.get("movements.flag.internal"), Tone.INFO));
        }
        if (row.anomaly()) {
            Badge anomaly = new Badge(messages.get("movements.flag.anomaly"), Tone.WARNING);
            QuickTooltip.install(anomaly, messages.get("movements.flag.anomaly.tooltip"));
            flags.getChildren().add(anomaly);
        }
        return flags;
    }

    private Node sourceCell(MovementRowVm row) {
        CopyableText source = new CopyableText(row.sourceText(), row.sourceCopyValue(),
                messages.get("source.copy"));
        Tooltip.install(source, new Tooltip(row.sourceTooltip()));
        return source;
    }

    private void wireFilters() {
        direction.selectedProperty().addListener((observable, previous, chosen) -> {
            if (!restoring && chosen != null) {
                presenter.setDirection(chosen);
            }
        });
        accountFilter.valueProperty().addListener((observable, previous, chosen) -> {
            if (!restoring && chosen != null) {
                presenter.setAccount(Optional.ofNullable(chosen.accountId()));
            }
        });
    }

    private void restoreFilters(FilterState state) {
        restoring = true;
        direction.setSelected(state.direction());
        restoring = false;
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
