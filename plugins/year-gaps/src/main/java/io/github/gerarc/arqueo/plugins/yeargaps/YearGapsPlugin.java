package io.github.gerarc.arqueo.plugins.yeargaps;

import io.github.gerarc.arqueo.pluginapi.domain.account.api.ListAccountYearsServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.account.api.ReadAccountCoverageServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.account.model.AccountCoverageInfo;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.controller.ViewContribution;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** A view that lists, per year and account, how many periods the statements leave uncovered. */
public final class YearGapsPlugin implements ArqueoPlugin {

    @Override
    public void register(PluginContext context) {
        ListAccountYearsServicePort years = context.port(ListAccountYearsServicePort.class);
        ReadAccountCoverageServicePort coverage = context.port(ReadAccountCoverageServicePort.class);
        context.contribute(new ViewContribution("yeargaps.view", "Year gaps", () -> build(years, coverage)));
    }

    private static ScrollPane build(ListAccountYearsServicePort years, ReadAccountCoverageServicePort coverage) {
        VBox box = new VBox(8);
        box.setStyle("-fx-padding: 24;");
        Label title = new Label("Uncovered periods per account");
        title.getStyleClass().add("uk-section-title");
        box.getChildren().addAll(title, new Label("Loading..."));
        Thread.startVirtualThread(() -> {
            List<String> lines = new ArrayList<>();
            for (int year : years.years()) {
                for (AccountCoverageInfo account : coverage.coverage(year)) {
                    lines.add(year + "  " + account.institution() + " ..." + account.last4() + ": "
                            + account.gaps().size() + " gap(s)");
                }
            }
            Platform.runLater(() -> {
                box.getChildren().remove(1);
                if (lines.isEmpty()) {
                    box.getChildren().add(new Label("Nothing imported yet."));
                }
                lines.forEach(line -> box.getChildren().add(new Label(line)));
            });
        });
        ScrollPane scroll = new ScrollPane(box);
        scroll.setFitToWidth(true);
        return scroll;
    }
}
