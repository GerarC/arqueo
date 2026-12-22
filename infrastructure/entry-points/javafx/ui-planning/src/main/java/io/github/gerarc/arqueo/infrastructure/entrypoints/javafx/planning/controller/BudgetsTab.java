package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller;

import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import java.util.function.BiConsumer;
import io.github.gerarc.arqueo.uikit.component.organism.ConfirmDialog;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.BudgetsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.BudgetsView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.PlanningTab;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.DeleteBudgetPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.ListBudgetProgressPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.SaveBudgetPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.BudgetVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.BudgetsVm;
import io.github.gerarc.arqueo.uikit.component.template.ReportPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.atom.UsageBar;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.PlanningControllerConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.PlanningControllerConstants.TOOLBAR_PADDING;

/**
 * The budgets tab: a monthly cap per expense category, with a bar that shows how much of it was spent in the latest
 * month of the range. States: OK, alert from 80 % of the cap, exceeded above it.
 */
public final class BudgetsTab implements PlanningTab, BudgetsView {

    private final Messages messages;
    private final CodeMessages codes;
    private final MoneyFormat money;
    private final BudgetsMapper mapper;
    private final ListBudgetProgressPresenter list;
    private final SaveBudgetPresenter save;
    private final DeleteBudgetPresenter delete;
    private final Supplier<Window> owner;
    private final BudgetDialog dialog;
    private final BiConsumer<Optional<UUID>, DateRange> openCategory;
    private final ReportPage page = new ReportPage();
    private final Button add;
    private final VBox root;
    private BudgetsVm current;

    public BudgetsTab(Messages messages, DisplayFormats formats, BudgetsMapper mapper,
            ListBudgetProgressPresenter list, SaveBudgetPresenter save, DeleteBudgetPresenter delete,
            Supplier<Window> owner,
            BiConsumer<Optional<UUID>, DateRange> openCategory) {
        this.openCategory = openCategory;
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.money = new MoneyFormat(formats);
        this.mapper = mapper;
        this.list = list;
        this.save = save;
        this.delete = delete;
        this.owner = owner;
        this.dialog = new BudgetDialog(messages);
        add = new Button(messages.get("planning.budget.add"));
        add.setDisable(true);
        add.setOnAction(event -> showDialog(Optional.empty(), Optional.empty()));
        HBox bar = new HBox(add);
        bar.setPadding(new Insets(TOOLBAR_PADDING, TOOLBAR_PADDING, 0, TOOLBAR_PADDING));
        root = new VBox(bar, page.root());
        VBox.setVgrow(page.root(), Priority.ALWAYS);
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    @Override
    public String title() {
        return messages.get("planning.tab.budgets");
    }

    @Override
    public Node root() {
        return root;
    }

    @Override
    public void start() {
        list.attach(this, mapper);
    }

    @Override
    public void load(Currency currency, DateRange range, Set<UUID> accounts) {
        list.load(currency, range, accounts);
    }

    @Override
    public void showLoading() {
        page.showLoading(messages.get("app.loading"));
    }

    @Override
    public void showNoCurrency() {
        current = null;
        add.setDisable(true);
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    @Override
    public void showError(ErrorVm error) {
        page.showError(messages.get("planning.budget.loadError", describe(error)));
    }

    @Override
    public void showBudgets(BudgetsVm budgets) {
        current = budgets;
        add.setDisable(budgets.expenseCategories().isEmpty());
        page.ready();
        if (budgets.budgets().isEmpty()) {
            page.content().getChildren().setAll(new EmptyState(messages.get("planning.budget.empty"),
                    messages.get("planning.budget.emptyHint")));
            return;
        }
        List<Node> nodes = new ArrayList<>();
        Label month = new MutedLabel(messages.get("planning.budget.month", budgets.month()));
        nodes.add(month);
        VBox rows = new VBox(GAP);
        budgets.budgets().forEach(budget -> rows.getChildren().add(row(budget, budgets.currency(), budgets.period())));
        nodes.add(new Card(null, rows));
        page.content().getChildren().setAll(nodes);
    }

    private Node row(BudgetVm budget, Currency currency, DateRange period) {
        Tone tone = switch (budget.status()) {
            case OK -> Tone.SUCCESS;
            case ALERT -> Tone.WARNING;
            case EXCEEDED -> Tone.DANGER;
        };
        TextButton name = new TextButton(budget.categoryLabel(),
                () -> openCategory.accept(Optional.of(budget.categoryId()), period));
        Label figures = new Label(messages.get("planning.budget.spentOfCap", money.format(budget.spent(), currency),
                money.format(budget.cap(), currency)));
        figures.getStyleClass().add("uk-muted");
        Badge status = new Badge(messages.get(switch (budget.status()) {
            case OK -> "planning.budget.status.ok";
            case ALERT -> "planning.budget.status.alert";
            case EXCEEDED -> "planning.budget.status.exceeded";
        }), tone);
        Label percent = new Label(String.format(java.util.Locale.ROOT, "%.0f %%", budget.share() * 100));
        Button edit = new Button(messages.get("classification.button.edit"));
        edit.setOnAction(event -> showDialog(Optional.of(budget.categoryId()),
                Optional.of(BigDecimal.valueOf(budget.cap()))));
        Button remove = new Button(messages.get("classification.button.delete"));
        remove.setOnAction(event -> confirmDelete(budget));
        HBox head = new HBox(GAP, name, status, percent);
        head.setAlignment(Pos.CENTER_LEFT);
        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(GAP, head, spacer, figures, edit, remove);
        top.setAlignment(Pos.CENTER_LEFT);
        return new VBox(6, top, new UsageBar(budget.share(), tone));
    }

    private void showDialog(Optional<UUID> category, Optional<BigDecimal> cap) {
        if (current == null) {
            return;
        }
        dialog.show(owner.get(), current.currency(), current.expenseCategories(), category, cap,
                (command, done, fail) -> save.save(command, saved -> {
                    done.run();
                    list.refresh();
                }, error -> fail.accept(describe(error))));
    }

    private void confirmDelete(BudgetVm budget) {
        if (!ConfirmDialog.ask(owner.get(), messages.get("planning.budget.deleteConfirm", budget.categoryLabel()),
                messages.get("classification.button.delete"), true)) {
            return;
        }
        delete.delete(budget.id(), list::refresh, error -> {
            page.showError(messages.get("planning.budget.loadError", describe(error)));
            list.refresh();
        });
    }

    private String describe(ErrorVm error) {
        if ("planning.invalidBudget".equals(error.code())) {
            return switch (error.params().getOrDefault("reason", "")) {
                case "capNotPositive" -> messages.get("planning.budget.error.capNotPositive");
                case "categoryNotExpense" -> messages.get("planning.budget.error.categoryNotExpense");
                default -> codes.describe(error.code(), error.params());
            };
        }
        return codes.describe(error.code(), error.params());
    }
}
