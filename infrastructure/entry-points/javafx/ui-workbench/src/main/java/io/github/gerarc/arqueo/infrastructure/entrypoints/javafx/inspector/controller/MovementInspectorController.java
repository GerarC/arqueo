package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.controller;

import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.controller.component.MovementDetailView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.mapper.MovementDetailMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.presenter.GetMovementDetailPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.viewmodel.MovementDetailVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.LoadingRow;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import java.util.function.Consumer;
import javafx.scene.layout.*;

import java.util.Objects;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.utils.constants.MovementInspectorControllerConstants.LOADING_LINES;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.utils.constants.MovementInspectorControllerConstants.WIDTH;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;

/**
 * The inspector: a panel that slides over the right side of the centre and tells everything about one movement, down
 * to the statement, page and line it comes from. It stays hidden until a movement is chosen; the logic lives in the
 * {@link GetMovementDetailPresenter}.
 */
public final class MovementInspectorController implements View {

    private final Messages messages;
    private final Consumer<String> classify;
    private final CodeMessages codes;
    private final MovementDetailMapper mapper;
    private final GetMovementDetailPresenter presenter;
    private final Label title = new Label();
    private final VBox body = new VBox(M);
    private final MovementDetailView detailView;
    private final VBox root = new VBox(8);

    public MovementInspectorController(Messages messages, MovementDetailMapper mapper,
            GetMovementDetailPresenter presenter, Consumer<String> classify) {
        this.classify = classify;
        this.messages = messages;
        this.detailView = new MovementDetailView(messages);
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        title.getStyleClass().add("uk-card-title");
        title.setText(messages.get("inspector.title"));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        IconButton close = new IconButton(Icon.CLOSE, messages.get("window.close"));
        close.setOnAction(event -> hide());
        HBox header = new HBox(8, title, spacer, close);
        header.setAlignment(Pos.CENTER_LEFT);
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("uk-page-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        root.getChildren().addAll(header, scroll);
        root.getStyleClass().addAll("uk-card", "arqueo-inspector");
        root.setPrefWidth(WIDTH);
        root.setMinWidth(WIDTH);
        root.setMaxWidth(WIDTH);
        Nodes.show(root, false);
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
        Nodes.show(root, true);
        presenter.load(query);
    }

    public void hide() {
        presenter.clear();
        Nodes.show(root, false);
    }

    @Override
    public void showLoading() {
        body.getChildren().setAll(new LoadingRow(LOADING_LINES));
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
        body.getChildren().setAll(detailView.build(detail));
        body.getChildren().add(new TextButton(messages.get("inspector.classify"),
                () -> classify.accept(detail.description())));
    }

    private static Label muted(String text) {
        Label label = new MutedLabel(Objects.requireNonNull(text));
        return label;
    }
}
