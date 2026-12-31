package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.FramedWindow;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import javafx.scene.layout.Region;
import javafx.geometry.VPos;
import javafx.scene.layout.FlowPane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.utils.constants.InternalTransfersControllerConstants.HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.utils.constants.InternalTransfersControllerConstants.WIDTH;

/** Builds the framed, non-blocking window of the internal transfers around the nodes the controller owns. */
public final class InternalTransfersWindow {

    private final Messages messages;

    public InternalTransfersWindow(Messages messages) {
        this.messages = messages;
    }

    /** @param owner the window it belongs to, or null */
    public Stage build(Window owner, Button detect, Node status, Node messageSlot, DataTable<?> table) {
        Label rule = new Label(messages.get("transfers.rule"));
        rule.setWrapText(true);
        rule.setMinHeight(Region.USE_PREF_SIZE);
        FlowPane actions = new FlowPane(12, 8, detect, status);
        actions.setRowValignment(VPos.CENTER);
        VBox content = new VBox(8, rule, actions, messageSlot, table);
        content.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);

        Stage created = new Stage();
        if (owner != null) {
            created.initOwner(owner);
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
}
