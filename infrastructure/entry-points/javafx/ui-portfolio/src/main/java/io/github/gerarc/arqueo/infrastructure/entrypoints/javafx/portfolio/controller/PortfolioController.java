package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller;

import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import io.github.gerarc.arqueo.uikit.component.atom.ConclusionLabel;
import javafx.scene.layout.VBox;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.component.template.ReportPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component.CompositionDonut;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component.DistributionBar;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component.HoldingsSections;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component.HoldingsTable;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component.PortfolioChart;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component.PortfolioTiles;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.mapper.PortfolioMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.presenter.GetPortfolioPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.MIN_COLUMN_WIDTH;

import java.util.ArrayList;
import java.util.List;

/**
 * The Portfolio view: what is held at the brokers, as the newest statement prints it, and how the total moved over the
 * statements. Its root is a scroll pane; the logic lives in the presenter.
 */
public final class PortfolioController implements View {

    private final Messages messages;
    private final DisplayFormats formats;
    private final CodeMessages codes;
    private final PortfolioTiles tiles;
    private final HoldingsSections sections;
    private final DistributionBar distribution;
    private final CompositionDonut donut;
    private final Runnable openMovements;
    private final PortfolioChart chart;
    private final PortfolioMapper mapper;
    private final GetPortfolioPresenter presenter;
    private final ReportPage page = new ReportPage();

    public PortfolioController(Messages messages, DisplayFormats formats, PortfolioMapper mapper,
            GetPortfolioPresenter presenter, Runnable openMovements) {
        this.openMovements = openMovements;
        this.messages = messages;
        this.formats = formats;
        this.codes = new CodeMessages(messages);
        MoneyFormat money = new MoneyFormat(formats);
        this.tiles = new PortfolioTiles(messages, formats, money);
        this.sections = new HoldingsSections(messages, formats, money, new HoldingsTable(messages, formats, money));
        this.distribution = new DistributionBar(messages, formats, money);
        this.donut = new CompositionDonut(messages, formats, money);
        this.chart = new PortfolioChart(messages, formats, money);
        this.mapper = mapper;
        this.presenter = presenter;
        page.showPlaceholder(new EmptyState(messages.get("portfolio.empty")));
    }

    public ScrollPane root() {
        return page.root();
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    /** Reads the portfolio if it has not been read yet. */
    public void loadOnce() {
        presenter.loadOnce();
    }

    /** Reads the portfolio again. */
    public void reload() {
        presenter.load();
    }

    @Override
    public void showLoading() {
        page.showLoading(messages.get("app.loading"));
    }

    @Override
    public void showEmpty() {
        page.showPlaceholder(new EmptyState(messages.get("portfolio.empty")));
    }

    @Override
    public void showError(ErrorVm error) {
        page.showError(messages.get("portfolio.loadError", codes.describe(error.code(), error.params())));
    }

    @Override
    public void showPortfolio(PortfolioVm portfolio) {
        page.ready();
        List<Node> nodes = new ArrayList<>();
        Label asOf = new MutedLabel(messages.get("portfolio.asOf", formats.date(portfolio.asOf())));
        nodes.add(asOf);
        if (portfolio.equityGain() != null && portfolio.equity().signum() != 0) {
            nodes.add(new ConclusionLabel(messages.get(portfolio.equityGain().signum() >= 0
                    ? "portfolio.conclusion.up" : "portfolio.conclusion.down",
                    new MoneyFormat(formats).format(portfolio.equityGain().abs(), portfolio.currency()))));
        }
        nodes.add(tiles.row(portfolio));
        nodes.add(new TextButton(messages.get("portfolio.movements"), openMovements));
        ResponsiveGrid overview = new ResponsiveGrid(MIN_COLUMN_WIDTH, GAP);
        overview.getChildren().addAll(
                new Card(messages.get("portfolio.card.distribution"), distribution.build(portfolio)),
                new Card(messages.get("portfolio.card.composition"), donut.build(portfolio)));
        nodes.add(overview);
        nodes.add(new Card(messages.get("portfolio.card.holdings"), sections.build(portfolio)));
        if (portfolio.history().size() > 1) {
            nodes.add(new Card(messages.get("portfolio.card.evolution"), chart.evolution(portfolio)));
        }
        if (!portfolio.fundRates().isEmpty()) {
            VBox rows = new VBox(GAP);
            portfolio.fundRates().forEach(fund -> {
                Label returns = new Label(fund.returns());
                returns.setWrapText(true);
                rows.getChildren().add(new VBox(new Label(fund.label()), returns, new MutedLabel(fund.period())));
            });
            Label basis = new MutedLabel(messages.get("portfolio.return.note"));
            basis.setWrapText(true);
            rows.getChildren().add(basis);
            nodes.add(new Card(messages.get("portfolio.card.returns"), rows));
        }
        Label note = new MutedLabel(messages.get("portfolio.note"));
        note.setWrapText(true);
        nodes.add(note);
        page.content().getChildren().setAll(nodes);
    }
}
