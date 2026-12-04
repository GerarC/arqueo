package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.mapper.InternalTransferMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.model.DetectInternalTransfersPresenterView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.model.ListInternalTransfersPresenterView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.model.RemoveInternalTransferPresenterView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter.DetectInternalTransfersPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter.ListInternalTransfersPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter.RemoveInternalTransferPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.viewmodel.DetectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.viewmodel.InternalTransferVm;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.FramedWindow;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.utils.constants.InternalTransfersControllerConstants.HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.utils.constants.InternalTransfersControllerConstants.WIDTH;

/**
 * The "Internal transfers" window: the rule in one sentence, a "Detect now" button, the list of detected transfers
 * with a "Remove" button per row and a status line. It does not block the main window.
 */
public final class InternalTransfersController implements ListInternalTransfersPresenterView,
        DetectInternalTransfersPresenterView, RemoveInternalTransferPresenterView {

    private final Messages messages;
    private final CodeMessages codes;
    private final ListInternalTransfersPresenter listing;
    private final DetectInternalTransfersPresenter detection;
    private final RemoveInternalTransferPresenter removal;
    private final InternalTransferMapper mapper;
    private final Supplier<Window> owner;

    private final DataTable<InternalTransferVm> table = new DataTable<>();
    private final VBox messageSlot = new VBox();
    private final Label status = new Label();
    private final Button detect;
    private Stage stage;
    private Runnable onMatchesChanged = () -> { };

    public InternalTransfersController(Messages messages, ListInternalTransfersPresenter listing,
            DetectInternalTransfersPresenter detection, RemoveInternalTransferPresenter removal,
            InternalTransferMapper mapper, Supplier<Window> owner) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.listing = listing;
        this.detection = detection;
        this.removal = removal;
        this.mapper = mapper;
        this.owner = owner;

        table.column(messages.get("transfers.column.date"), InternalTransferVm::dateText)
                .column(messages.get("transfers.column.amount"), InternalTransferVm::amountText, ColumnOption.RIGHT)
                .column(messages.get("transfers.column.from"), InternalTransferVm::fromAccount)
                .column(messages.get("transfers.column.to"), InternalTransferVm::toAccount)
                .column(messages.get("transfers.column.descriptionOut"), InternalTransferVm::descriptionOut)
                .column(messages.get("transfers.column.descriptionIn"), InternalTransferVm::descriptionIn)
                .nodeColumn(messages.get("transfers.column.actions"), this::removeButton, null)
                .placeholder(messages.get("transfers.empty.title"), messages.get("transfers.empty.text"));

        detect = new Button(messages.get("transfers.button.detect"));
        detect.setOnAction(event -> detectNow());
        status.getStyleClass().add("uk-muted");
    }

    /** Runs after the user removed a transfer or detection finished (the matches changed). */
    public void onMatchesChanged(Runnable listener) {
        this.onMatchesChanged = listener;
    }

    public void start() {
        listing.attach(this, mapper);
        detection.attach(this);
        removal.attach(this);
    }

    /** Opens the window (or brings it to the front) and loads every transfer. */
    public void open() {
        if (stage == null) {
            stage = buildStage();
        }
        messageSlot.getChildren().clear();
        status.setText("");
        stage.show();
        stage.toFront();
        listing.list();
    }

    private Stage buildStage() {
        Label rule = new Label(messages.get("transfers.rule"));
        rule.setWrapText(true);
        HBox actions = new HBox(12, detect, status);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(8, rule, actions, messageSlot, table);
        content.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);

        Stage created = new Stage();
        Window parent = owner.get();
        if (parent != null) {
            created.initOwner(parent);
        }
        created.setTitle(messages.get("transfers.window.title"));
        Scene scene = new Scene(FramedWindow.frame(created, created.getTitle(), content,
                new FramedWindowTexts(messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close"))), WIDTH, HEIGHT);
        // The window follows the application theme live.
        Theme.apply(scene);
        created.setScene(scene);
        return created;
    }

    private Node removeButton(InternalTransferVm row) {
        Button button = new Button(messages.get("transfers.button.remove"));
        button.setOnAction(event -> removal.remove(row.matchId()));
        return button;
    }

    private void detectNow() {
        detect.setDisable(true);
        messageSlot.getChildren().clear();
        detection.detect();
    }

    private void showError(ErrorVm error) {
        messageSlot.getChildren().setAll(new Banner(Tone.DANGER, messages.get("transfers.error",
                codes.describe(error.code(), error.params())), null, null));
    }

    // ------------------------------------------------------------------------------------ views

    @Override
    public void transfersListed(List<InternalTransferVm> transfers) {
        table.setItems(transfers);
    }

    @Override
    public void listFailed(ErrorVm error) {
        showError(error);
    }

    @Override
    public void detected(DetectionVm result) {
        detect.setDisable(false);
        status.setText(messages.get("transfers.status", String.valueOf(result.created()),
                String.valueOf(result.active())));
        listing.list();
        onMatchesChanged.run();
    }

    @Override
    public void detectionFailed(ErrorVm error) {
        detect.setDisable(false);
        showError(error);
    }

    @Override
    public void transferRemoved(UUID matchId) {
        messageSlot.getChildren().clear();
        listing.list();
        onMatchesChanged.run();
    }

    @Override
    public void removeFailed(ErrorVm error) {
        showError(error);
        listing.list();
    }
}
