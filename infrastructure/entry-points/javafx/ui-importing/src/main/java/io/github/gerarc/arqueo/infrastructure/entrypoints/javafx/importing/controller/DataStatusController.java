package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller;

import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import javafx.geometry.Pos;
import javafx.scene.Node;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiPendingItem;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.List;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.utils.constants.DataStatusConstants.GAP;

/** The line above the views that says how far the statements go and which ones are still to import. */
public final class DataStatusController {

    private final UiContext ui;
    private final GetCoverageReportServicePort coverage;
    private final Label text = new MutedLabel("");
    private final HBox line;
    private final Runnable importFiles;
    private String late = "";

    public DataStatusController(UiContext ui, GetCoverageReportServicePort coverage, Runnable importFiles) {
        this.ui = ui;
        this.coverage = coverage;
        this.importFiles = importFiles;
        text.setWrapText(true);
        // The sentence wraps instead of widening the window; the button keeps its size.
        text.setMinWidth(0);
        text.setMinHeight(Region.USE_PREF_SIZE);
        TextButton load = new TextButton(ui.messages().get("dataStatus.import"), importFiles);
        load.setMinWidth(Region.USE_PREF_SIZE);
        this.line = new HBox(GAP, text, load);
        line.setAlignment(Pos.CENTER_LEFT);
        line.getStyleClass().add("arqueo-data-status");
        show(false);
    }

    /** The accounts whose statements stop before the others, as one item with the import as its way out. */
    public List<UiPendingItem> pending() {
        return late.isEmpty() ? List.of() : List.of(new UiPendingItem(Tone.WARNING,
                ui.messages().get("dataStatus.pending", late), ui.messages().get("dataStatus.import"), importFiles));
    }

    public Node root() {
        return line;
    }

    public void refresh() {
        BackgroundCalls.run(ui.background(), ui.ui(), coverage::getCoverageReport, this::render, error -> show(false));
    }

    private void render(CoverageReport report) {
        report.completeUntil().ifPresentOrElse(until -> {
            late = report.lagging().stream()
                    .map(account -> ui.accountLabel().apply(account.accountId())
                            .orElseGet(() -> ui.labels().account(account.account())))
                    .distinct().collect(Collectors.joining(", "));
            String date = ui.formats().date(until);
            text.setText(late.isEmpty() ? ui.messages().get("dataStatus.upTo", date)
                    : ui.messages().get("dataStatus.missing", date, late));
            show(true);
        }, () -> show(false));
    }

    private void show(boolean visible) {
        line.setVisible(visible);
        line.setManaged(visible);
    }
}
