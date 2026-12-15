package io.github.gerarc.arqueo.example.view;

import io.github.gerarc.arqueo.pluginapi.domain.account.api.ListAccountYearsServicePort;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.controller.ViewContribution;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.VIEW_ID;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.VIEW_TITLE;

/** A view that reads from a port off the UI thread and then updates its labels on it. */
public final class ExampleViews {

    private ExampleViews() {
    }

    public static ViewContribution overview(ListAccountYearsServicePort years) {
        return new ViewContribution(VIEW_ID, VIEW_TITLE, () -> {
            Label summary = new Label("Loading...");
            Thread.startVirtualThread(() -> {
                int count = years.years().size();
                Platform.runLater(() -> summary.setText("Years with imported statements: " + count));
            });
            Label title = new Label("Hello from a plugin view");
            title.getStyleClass().add("uk-section-title");
            VBox box = new VBox(12, title, summary);
            box.setStyle("-fx-padding: 24;");
            return box;
        });
    }
}
