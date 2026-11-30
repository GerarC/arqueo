package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.utils.constants.MovementInspectorControllerConstants.SOURCES_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.utils.constants.MovementInspectorControllerConstants.WIDTH;

import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.mapper.MovementDetailMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.model.SourceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.presenter.GetMovementDetailPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.viewmodel.MovementDetailVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.CopyableText;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The inspector: a panel that slides over the right side of the centre and tells everything about one movement, down
 * to the statement, page and line it comes from. It stays hidden until a movement is chosen; the logic lives in the
 * {@link GetMovementDetailPresenter}.
 */
public final class MovementInspectorController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final MovementDetailMapper mapper;
    private final GetMovementDetailPresenter presenter;
    private final Label title = new Label();
    private final VBox body = new VBox(12);
    private final VBox root = new VBox(8);

    public MovementInspectorController(Messages messages, MovementDetailMapper mapper,
            GetMovementDetailPresenter presenter) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        title.getStyleClass().add("uk-card-title");
        title.setText(messages.get("inspector.title"));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button close = new Button("×");
        close.getStyleClass().add("uk-chip-remove");
        close.setOnAction(event -> hide());
        HBox header = new HBox(8, title, spacer, close);
        header.setAlignment(Pos.CENTER_LEFT);
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("arqueo-summary");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        root.getChildren().addAll(header, scroll);
        root.getStyleClass().addAll("uk-card", "arqueo-inspector");
        root.setPrefWidth(WIDTH);
        root.setMinWidth(WIDTH);
        root.setMaxWidth(WIDTH);
        root.setVisible(false);
        root.setManaged(false);
    }

    /** The panel, to be laid over the centre of the window. */
    public Region root() {
        return root;
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    /** Opens the panel on a movement. */
    public void inspect(MovementDetailQuery query) {
        root.setVisible(true);
        root.setManaged(true);
        presenter.load(query);
    }

    public void hide() {
        presenter.clear();
        root.setVisible(false);
        root.setManaged(false);
    }

    @Override
    public void showLoading() {
        body.getChildren().setAll(muted(messages.get("app.loading")));
    }

    @Override
    public void showNotFound() {
        body.getChildren().setAll(new Banner(Tone.WARNING, messages.get("inspector.notFound")));
    }

    @Override
    public void showError(ErrorVm error) {
        String text = codes.describe(error.code(), error.params());
        body.getChildren().setAll(new Banner(Tone.DANGER, messages.get("inspector.loadError", text)));
    }

    @Override
    public void showDetail(MovementDetailVm detail) {
        Label description = new Label(detail.description());
        description.setWrapText(true);
        description.getStyleClass().add("arqueo-inspector-description");

        AmountLabel amount = new AmountLabel(detail.amount(), ignored -> detail.amountText());
        amount.getStyleClass().add("arqueo-kpi-value");

        GridPane facts = new GridPane();
        facts.setHgap(12);
        facts.setVgap(6);
        int row = 0;
        row = fact(facts, row, "inspector.field.date", new Label(detail.dateText()));
        row = fact(facts, row, "inspector.field.account", new Label(detail.accountLabel()));
        row = fact(facts, row, "inspector.field.type", new Label(detail.typeText()));
        row = fact(facts, row, "inspector.field.category", new Label(detail.categoryText()));
        row = fact(facts, row, "inspector.field.kind", new Label(detail.kindText()));
        if (detail.internalTransfer()) {
            fact(facts, row, "inspector.field.flags",
                    new Badge(messages.get("inspector.flag.internal"), Tone.INFO));
        }

        Label sourcesTitle = new Label(messages.get("inspector.sources", detail.sources().size()));
        sourcesTitle.getStyleClass().add("uk-card-title");
        DataTable<SourceVm> sources = new DataTable<SourceVm>()
                .column(messages.get("inspector.column.period"), SourceVm::periodText)
                .nodeColumn(messages.get("inspector.column.document"),
                        source -> new CopyableText(source.documentPrefix(), source.documentFull(),
                                messages.get("source.copy")), null)
                .column(messages.get("inspector.column.position"), SourceVm::positionText)
                .column(messages.get("inspector.column.balance"), SourceVm::balanceText, ColumnOption.RIGHT)
                .placeholder(messages.get("inspector.sources.empty"), null);
        sources.setItems(detail.sources());
        sources.setPrefHeight(SOURCES_HEIGHT);

        body.getChildren().setAll(description, amount, facts, sourcesTitle, sources);
        body.setPadding(new Insets(0, 4, 0, 0));
    }

    private int fact(GridPane grid, int row, String labelKey, javafx.scene.Node value) {
        Label label = new Label(messages.get(labelKey));
        label.getStyleClass().add("uk-muted");
        grid.add(label, 0, row);
        grid.add(value, 1, row);
        return row + 1;
    }

    private static Label muted(String text) {
        Label label = new Label(Objects.requireNonNull(text));
        label.getStyleClass().add("uk-muted");
        return label;
    }
}
