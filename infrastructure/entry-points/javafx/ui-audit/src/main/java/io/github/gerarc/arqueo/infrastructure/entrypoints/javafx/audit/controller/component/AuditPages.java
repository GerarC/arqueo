package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller.component;

import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.Figure;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditViewsControllerConstants.KPI_MIN_WIDTH;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.L;

/** The content of the three audit views: a KPI row followed by the tables of that view. */
public final class AuditPages {

    private final Messages messages;
    private final AuditTables tables;
    private final FindingsTables findings;
    private final Runnable openTransfers;

    public AuditPages(Messages messages, Runnable openTransfers) {
        this.messages = messages;
        this.tables = new AuditTables(messages);
        this.findings = new FindingsTables(messages);
        this.openTransfers = openTransfers;
    }

    public List<Node> documents(AuditVm report) {
        return List.of(kpis(
                        kpi("audit.kpi.statements", report.statements().size(), Tone.NEUTRAL),
                        kpi("audit.kpi.documents", report.documents().size(), Tone.NEUTRAL),
                        kpi("audit.kpi.issues", report.issues().size(), report.issues().isEmpty() ? Tone.SUCCESS
                                : Tone.WARNING)),
                new Card(messages.get("audit.card.statements"), tables.statements(report.statements(), false)),
                new Card(messages.get("audit.card.documents"), tables.documents(report.documents())),
                new Card(messages.get("audit.card.issues"), tables.issues(report.issues())));
    }

    public List<Node> reconciliation(AuditVm report) {
        Button transfers = new Button(messages.get("transfers.action.open"));
        transfers.setOnAction(event -> openTransfers.run());
        return List.of(kpis(
                        kpi("audit.kpi.statements", report.statements().size(), Tone.NEUTRAL),
                        kpi("audit.kpi.unchained", report.unchainedStatements(),
                                report.unchainedStatements() == 0 ? Tone.SUCCESS : Tone.WARNING)),
                new Card(messages.get("audit.card.reconciliation"), tables.statements(report.statements(), true)),
                note("audit.reconciliation.note"), new HBox(M, transfers));
    }

    public List<Node> audit(AuditVm report) {
        int docsAndIssues = report.errorIssues() + report.rejectedDocuments();
        List<Node> page = new ArrayList<>(List.of(kpis(
                kpi("audit.kpi.jumps", report.jumps().size(), report.jumps().isEmpty() ? Tone.SUCCESS
                        : Tone.DANGER),
                kpi("audit.kpi.duplicates", report.duplicates().size(),
                        report.duplicates().isEmpty() ? Tone.SUCCESS : Tone.WARNING),
                kpi("audit.kpi.unclassified", report.unclassified().size(), Tone.INFO),
                kpi("audit.kpi.withoutSource", report.withoutSource().size(),
                        report.withoutSource().isEmpty() ? Tone.SUCCESS : Tone.WARNING),
                kpi("audit.kpi.docsIssues", docsAndIssues, docsAndIssues == 0 ? Tone.SUCCESS : Tone.DANGER))));
        // What has findings comes first; a section with nothing is one line at the end.
        List<Node> quiet = new ArrayList<>();
        section(page, quiet, "audit.card.jumps", "audit.empty.jumps", report.jumps(), findings::jumps);
        section(page, quiet, "audit.card.issues", "audit.empty.issues", report.issues(), tables::issues);
        section(page, quiet, "audit.card.duplicates", "audit.empty.duplicates", report.duplicates(),
                findings::duplicates);
        section(page, quiet, "audit.card.withoutSource", "audit.empty.flagged", report.withoutSource(),
                findings::flagged);
        section(page, quiet, "audit.card.unclassified", "audit.empty.flagged", report.unclassified(),
                findings::flagged);
        page.addAll(quiet);
        if (!report.unclassified().isEmpty()) {
            page.add(note("audit.unclassified.note"));
        }
        return page;
    }

    private <T> void section(List<Node> page, List<Node> quiet, String titleKey, String emptyKey, List<T> rows,
            Function<List<T>, Node> table) {
        if (rows.isEmpty()) {
            quiet.add(new MutedLabel(messages.get(titleKey) + ": " + messages.get(emptyKey), true));
        } else {
            page.add(new Card(messages.get(titleKey), table.apply(rows)));
        }
    }

    private ResponsiveGrid kpis(Node... tiles) {
        ResponsiveGrid grid = new ResponsiveGrid(KPI_MIN_WIDTH, L);
        grid.getChildren().addAll(tiles);
        return grid;
    }

    private Card kpi(String labelKey, int value, Tone tone) {
        return new Card(null, new Figure(messages.get(labelKey), String.valueOf(value)).compact(), tone);
    }

    private Label note(String key) {
        Label note = new MutedLabel(messages.get(key));
        note.setWrapText(true);
        return note;
    }
}
