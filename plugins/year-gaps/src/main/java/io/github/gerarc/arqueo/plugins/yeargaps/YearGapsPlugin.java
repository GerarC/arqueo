package io.github.gerarc.arqueo.plugins.yeargaps;

import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
import io.github.gerarc.arqueo.domain.coverage.model.YearOverview;
import io.github.gerarc.arqueo.pluginapi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.PluginContext;
import io.github.gerarc.arqueo.pluginapi.ui.ViewContribution;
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
        ListYearsServicePort years = context.port(ListYearsServicePort.class);
        GetYearOverviewServicePort overview = context.port(GetYearOverviewServicePort.class);
        context.contribute(new ViewContribution("yeargaps.view", "Year gaps", () -> build(years, overview)));
    }

    private static ScrollPane build(ListYearsServicePort years, GetYearOverviewServicePort overview) {
        VBox box = new VBox(8);
        box.setStyle("-fx-padding: 24;");
        Label title = new Label("Uncovered periods per account");
        title.getStyleClass().add("uk-section-title");
        box.getChildren().addAll(title, new Label("Loading..."));
        Thread.startVirtualThread(() -> {
            List<String> lines = new ArrayList<>();
            for (YearEntry entry : years.listYears()) {
                YearOverview year = overview.getYearOverview(entry.year());
                for (AccountYear account : year.accounts()) {
                    lines.add(entry.year() + "  " + account.account().institution().code() + " ..."
                            + account.account().last4() + ": " + account.gaps().size() + " gap(s)");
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
