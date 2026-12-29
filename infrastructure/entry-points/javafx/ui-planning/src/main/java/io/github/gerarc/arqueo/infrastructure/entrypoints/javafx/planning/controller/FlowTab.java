package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.RIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.LEFT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.PlanningControllerConstants.FLOW_LIST_BELOW_WIDTH;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import io.github.gerarc.arqueo.uikit.component.molecule.KeyValueRows;
import io.github.gerarc.arqueo.uikit.component.atom.SectionTitle;
import javafx.scene.control.ScrollPane;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.FlowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.FlowView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.PlanningTab;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.GetFlowDiagramPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.FlowVm;
import io.github.gerarc.arqueo.uikit.component.template.ReportPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.organism.SankeyChart;
import javafx.scene.Node;
import javafx.scene.control.Label;

import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.PlanningControllerConstants.FLOW_MIN_WIDTH;

/**
 * The flow tab: where the income of the range went, as a Sankey diagram from income by category, through the total,
 * to spending by category and what was saved. A deficit (spending above income) is drawn, never hidden.
 */
public final class FlowTab implements PlanningTab, FlowView {

    private final Messages messages;
    private final CodeMessages codes;
    private final MoneyFormat money;
    private final FlowMapper mapper;
    private final GetFlowDiagramPresenter presenter;
    private final ReportPage page = new ReportPage();
    private final SankeyChart chart = new SankeyChart();
    private final VBox list = new VBox(M);
    private final Node sideways = scrolling(chart);
    /** The diagram, or the same figures as two lists where the diagram cannot be read. */
    private final VBox diagram = new VBox(sideways);

    public FlowTab(Messages messages, MoneyFormat money, FlowMapper mapper, GetFlowDiagramPresenter presenter) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.money = money;
        this.mapper = mapper;
        this.presenter = presenter;
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
        diagram.setMinWidth(0);
        diagram.widthProperty().addListener((observable, previous, width) -> {
            Node wanted = width.doubleValue() > 0 && width.doubleValue() < FLOW_LIST_BELOW_WIDTH ? list : sideways;
            if (diagram.getChildren().getFirst() != wanted) {
                diagram.getChildren().setAll(wanted);
            }
        });
    }

    private Node side(FlowVm flow, int column, String titleKey) {
        KeyValueRows rows = new KeyValueRows();
        flow.nodes().stream().filter(node -> node.column() == column)
                .forEach(node -> rows.add(node.label(), money.format(node.value(), flow.currency())));
        return new VBox(S, new SectionTitle(messages.get(titleKey)), rows);
    }

    @Override
    public String title() {
        return messages.get("planning.tab.flow");
    }

    @Override
    public Node root() {
        return page.root();
    }

    @Override
    public void start() {
        presenter.attach(this, mapper);
    }

    @Override
    public void load(Currency currency, DateRange range, Set<UUID> accounts) {
        presenter.load(currency, range, accounts);
    }

    @Override
    public void showLoading() {
        page.showLoading(messages.get("app.loading"));
    }

    @Override
    public void showNoCurrency() {
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    @Override
    public void showError(ErrorVm error) {
        page.showError(messages.get("planning.flow.loadError", codes.describe(error.code(), error.params())));
    }

    /** The diagram with its labels needs some width: under it, it scrolls sideways instead of squeezing. */
    private static Node scrolling(SankeyChart chart) {
        ScrollPane scroll = new ScrollPane(chart);
        scroll.setFitToHeight(true);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("uk-page-scroll");
        scroll.viewportBoundsProperty().addListener((observable, previous, bounds) ->
                chart.setPrefWidth(Math.max(FLOW_MIN_WIDTH, bounds.getWidth())));
        return scroll;
    }

    @Override
    public void showFlow(FlowVm flow) {
        page.ready();
        if (flow.empty()) {
            page.content().getChildren().setAll(new EmptyState(messages.get("planning.flow.empty")));
            return;
        }
        chart.setData(flow.nodes(), flow.links());
        list.getChildren().setAll(side(flow, LEFT, "planning.flow.sources"),
                side(flow, RIGHT, "planning.flow.destinations"));
        List<Node> nodes = new ArrayList<>();
        Label totals = new Label(messages.get("planning.flow.totals", money.format(flow.income(), flow.currency()),
                money.format(flow.spending(), flow.currency())));
        totals.getStyleClass().add("uk-muted");
        totals.setWrapText(true);
        totals.setMinHeight(Region.USE_PREF_SIZE);
        nodes.add(totals);
        nodes.add(new Card(messages.get("planning.flow.title"), diagram));
        if (flow.deficit()) {
            Label note = new MutedLabel(messages.get("planning.flow.deficitNote"));
            note.setWrapText(true);
            nodes.add(note);
        }
        page.content().getChildren().setAll(nodes);
    }
}
