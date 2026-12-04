package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.ImportBarController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.controller.PrivacyController;
import io.github.gerarc.arqueo.uikit.component.molecule.WindowControls;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/** The top bar: it is also the title bar of the frameless window. */
public final class TopBar {

    private TopBar() {
    }

    public static Region build(Messages messages, String windowTitle, Region healthPill, PrivacyController privacy,
            ImportBarController importBar, Runnable openTransfers, Runnable openClassification, Runnable openTax,
            Stage stage) {
        Label title = new Label(windowTitle);
        title.getStyleClass().add("uk-app-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button transfers = new Button(messages.get("transfers.action.open"));
        transfers.setOnAction(event -> openTransfers.run());
        Button classification = new Button(messages.get("classification.action.open"));
        classification.setOnAction(event -> openClassification.run());
        Button tax = new Button(messages.get("tax.action.open"));
        tax.setOnAction(event -> openTax.run());
        HBox bar = new HBox(12, title, spacer, healthPill, privacy.button(), importBar.toolbarMenu(), transfers,
                classification, tax,
                new WindowControls(stage, messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close")));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().addAll("uk-toolbar", "arqueo-top-bar");
        return bar;
    }
}
