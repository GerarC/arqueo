package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.mapper.AuditMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.presenter.GetAuditReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm.DocumentVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm.DuplicateVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm.FlaggedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm.IssueVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm.JumpVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm.StatementVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.component.organism.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * The three views fed by the audit report: Documents, Reconciliation and Audit. They share one presenter (one
 * load serves all three and the health pill); each view has its own scroll pane as root.
 */
public final class AuditViewsController implements GetAuditReportPresenter.View {

    private static final double GAP = 16;
    private static final double TABLE_HEIGHT = 300;

    /** One view: a scroll pane with a notice area, a loading line and the content. */
    private static final class Page {
        private final VBox notice = new VBox(6);
        private final Label loading = new Label();
        private final VBox content = new VBox(GAP);
        private final ScrollPane root;

        Page() {
            loading.getStyleClass().add("uk-muted");
            VBox column = new VBox(GAP, notice, loading, content);
            column.getStyleClass().add("arqueo-summary-content");
            root = new ScrollPane(column);
            root.setFitToWidth(true);
            root.getStyleClass().add("arqueo-summary");
        }
    }

    private final Messages messages;
    private final CodeMessages codes;
    private final AuditMapper mapper;
    private final GetAuditReportPresenter presenter;
    private final Runnable openTransfers;
    private final Consumer<AuditVm> onReport;
    private final Page documents = new Page();
    private final Page reconciliation = new Page();
    private final Page audit = new Page();

    public AuditViewsController(Messages messages, AuditMapper mapper, GetAuditReportPresenter presenter,
            Runnable openTransfers, Consumer<AuditVm> onReport) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        this.openTransfers = openTransfers;
        this.onReport = onReport;
    }

    public ScrollPane documentsRoot() {
        return documents.root;
    }

    public ScrollPane reconciliationRoot() {
        return reconciliation.root;
    }

    public ScrollPane auditRoot() {
        return audit.root;
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    @Override
    public void showLoading() {
        for (Page page : List.of(documents, reconciliation, audit)) {
            page.loading.setText(messages.get("app.loading"));
        }
    }

    @Override
    public void showError(ErrorVm error) {
        String text = messages.get("audit.loadError", codes.describe(error.code(), error.params()));
        for (Page page : List.of(documents, reconciliation, audit)) {
            page.loading.setText("");
            page.content.getChildren().clear();
            page.notice.getChildren().setAll(new Banner(Tone.DANGER, text));
        }
    }

    @Override
    public void showReport(AuditVm report) {
        for (Page page : List.of(documents, reconciliation, audit)) {
            page.loading.setText("");
            page.notice.getChildren().clear();
        }
        documents.content.getChildren().setAll(documentsContent(report));
        reconciliation.content.getChildren().setAll(reconciliationContent(report));
        audit.content.getChildren().setAll(auditContent(report));
        onReport.accept(report);
    }

    // ----------------------------------------------------------------------------------------- Documents

    private List<Node> documentsContent(AuditVm report) {
        ResponsiveGrid kpis = new ResponsiveGrid(200, GAP);
        kpis.getChildren().addAll(
                kpi("audit.kpi.statements", report.statements().size(), Tone.NEUTRAL),
                kpi("audit.kpi.documents", report.documents().size(), Tone.NEUTRAL),
                kpi("audit.kpi.issues", report.issues().size(), report.issues().isEmpty() ? Tone.SUCCESS
                        : Tone.WARNING));
        return List.of(kpis,
                new Card(messages.get("audit.card.statements"), statementsTable(report.statements(), false)),
                new Card(messages.get("audit.card.documents"), documentsTable(report.documents())),
                new Card(messages.get("audit.card.issues"), issuesTable(report.issues())));
    }

    // ------------------------------------------------------------------------------------ Reconciliation

    private List<Node> reconciliationContent(AuditVm report) {
        ResponsiveGrid kpis = new ResponsiveGrid(200, GAP);
        kpis.getChildren().addAll(
                kpi("audit.kpi.statements", report.statements().size(), Tone.NEUTRAL),
                kpi("audit.kpi.unchained", report.unchainedStatements(),
                        report.unchainedStatements() == 0 ? Tone.SUCCESS : Tone.WARNING));
        Button transfers = new Button(messages.get("transfers.action.open"));
        transfers.setOnAction(event -> openTransfers.run());
        Label hint = new Label(messages.get("audit.reconciliation.note"));
        hint.getStyleClass().add("uk-muted");
        hint.setWrapText(true);
        HBox actions = new HBox(12, transfers);
        return List.of(kpis,
                new Card(messages.get("audit.card.reconciliation"), statementsTable(report.statements(), true)),
                hint, actions);
    }

    // ----------------------------------------------------------------------------------------------- Audit

    private List<Node> auditContent(AuditVm report) {
        ResponsiveGrid kpis = new ResponsiveGrid(200, GAP);
        int docsAndIssues = report.errorIssues() + report.rejectedDocuments();
        kpis.getChildren().addAll(
                kpi("audit.kpi.jumps", report.jumps().size(), report.jumps().isEmpty() ? Tone.SUCCESS : Tone.DANGER),
                kpi("audit.kpi.duplicates", report.duplicates().size(),
                        report.duplicates().isEmpty() ? Tone.SUCCESS : Tone.WARNING),
                kpi("audit.kpi.unclassified", report.unclassified().size(), Tone.INFO),
                kpi("audit.kpi.withoutSource", report.withoutSource().size(),
                        report.withoutSource().isEmpty() ? Tone.SUCCESS : Tone.WARNING),
                kpi("audit.kpi.docsIssues", docsAndIssues, docsAndIssues == 0 ? Tone.SUCCESS : Tone.DANGER));
        Label note = new Label(messages.get("audit.unclassified.note"));
        note.getStyleClass().add("uk-muted");
        note.setWrapText(true);
        return List.of(kpis,
                new Card(messages.get("audit.card.jumps"), jumpsTable(report.jumps())),
                new Card(messages.get("audit.card.duplicates"), duplicatesTable(report.duplicates())),
                new Card(messages.get("audit.card.issues"), issuesTable(report.issues())),
                new Card(messages.get("audit.card.withoutSource"), flaggedTable(report.withoutSource())),
                new Card(messages.get("audit.card.unclassified"), flaggedTable(report.unclassified())),
                note);
    }

    // ---------------------------------------------------------------------------------------------- pieces

    private Card kpi(String titleKey, int value, Tone tone) {
        Label label = new Label(String.valueOf(value));
        label.getStyleClass().add("arqueo-kpi-value");
        return new Card(messages.get(titleKey), label, tone);
    }

    private static Node badge(String text, Tone tone) {
        return new Badge(text, tone);
    }

    private DataTable<StatementVm> statementsTable(List<StatementVm> rows, boolean figures) {
        DataTable<StatementVm> table = new DataTable<StatementVm>()
                .column(messages.get("audit.column.period"), StatementVm::periodText)
                .column(messages.get("audit.column.account"), StatementVm::accountLabel)
                .column(messages.get("audit.column.kind"), StatementVm::kindText);
        if (figures) {
            table.column(messages.get("audit.column.opening"), StatementVm::openingText, ColumnOption.RIGHT)
                    .column(messages.get("audit.column.net"), StatementVm::netText, ColumnOption.RIGHT)
                    .column(messages.get("audit.column.closing"), StatementVm::closingText, ColumnOption.RIGHT)
                    .column(messages.get("audit.column.difference"), StatementVm::differenceText,
                            ColumnOption.RIGHT)
                    .nodeColumn(messages.get("audit.column.chain"), row -> badge(row.chainText(), row.chainTone()),
                            Comparator.comparing(StatementVm::chainText));
        } else {
            table.column(messages.get("audit.column.parser"), StatementVm::parserText)
                    .column(messages.get("audit.column.hash"), StatementVm::shaPrefix);
        }
        table.nodeColumn(messages.get("audit.column.reconciliation"),
                row -> badge(row.reconciliationText(), row.reconciliationTone()),
                Comparator.comparing(StatementVm::reconciliationText));
        table.placeholder(messages.get("audit.empty.statements"), null);
        table.setItems(rows);
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }

    private DataTable<DocumentVm> documentsTable(List<DocumentVm> rows) {
        DataTable<DocumentVm> table = new DataTable<DocumentVm>()
                .column(messages.get("audit.column.hash"), DocumentVm::shaPrefix)
                .nodeColumn(messages.get("audit.column.status"), row -> badge(row.statusText(), row.statusTone()),
                        Comparator.comparing(DocumentVm::statusText))
                .column(messages.get("audit.column.parser"), DocumentVm::parserText)
                .formattedColumn(messages.get("audit.column.attempts"), DocumentVm::attempts, String::valueOf,
                        ColumnOption.RIGHT)
                .placeholder(messages.get("audit.empty.documents"), null);
        table.setItems(rows);
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }

    private DataTable<IssueVm> issuesTable(List<IssueVm> rows) {
        DataTable<IssueVm> table = new DataTable<IssueVm>()
                .column(messages.get("audit.column.hash"), IssueVm::shaPrefix)
                .nodeColumn(messages.get("audit.column.severity"),
                        row -> badge(row.severityText(), row.severityTone()),
                        Comparator.comparing(IssueVm::severityText))
                .column(messages.get("audit.column.issue"), IssueVm::text)
                .placeholder(messages.get("audit.empty.issues"), null);
        table.setItems(rows);
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }

    private DataTable<JumpVm> jumpsTable(List<JumpVm> rows) {
        DataTable<JumpVm> table = new DataTable<JumpVm>()
                .column(messages.get("audit.column.date"), JumpVm::dateText)
                .column(messages.get("audit.column.account"), JumpVm::accountLabel)
                .column(messages.get("audit.column.description"), JumpVm::description)
                .column(messages.get("audit.column.expected"), JumpVm::expectedText, ColumnOption.RIGHT)
                .column(messages.get("audit.column.printed"), JumpVm::printedText, ColumnOption.RIGHT)
                .column(messages.get("audit.column.difference"), JumpVm::differenceText, ColumnOption.RIGHT)
                .placeholder(messages.get("audit.empty.jumps"), null);
        table.setItems(rows);
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }

    private DataTable<DuplicateVm> duplicatesTable(List<DuplicateVm> rows) {
        DataTable<DuplicateVm> table = new DataTable<DuplicateVm>()
                .column(messages.get("audit.column.date"), DuplicateVm::dateText)
                .column(messages.get("audit.column.account"), DuplicateVm::accountLabel)
                .column(messages.get("audit.column.description"), DuplicateVm::description)
                .column(messages.get("audit.column.amount"), DuplicateVm::amountText, ColumnOption.RIGHT)
                .formattedColumn(messages.get("audit.column.times"), DuplicateVm::count, String::valueOf,
                        ColumnOption.RIGHT)
                .placeholder(messages.get("audit.empty.duplicates"), null);
        table.setItems(rows);
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }

    private DataTable<FlaggedVm> flaggedTable(List<FlaggedVm> rows) {
        DataTable<FlaggedVm> table = new DataTable<FlaggedVm>()
                .column(messages.get("audit.column.date"), FlaggedVm::dateText)
                .column(messages.get("audit.column.account"), FlaggedVm::accountLabel)
                .column(messages.get("audit.column.description"), FlaggedVm::description)
                .column(messages.get("audit.column.type"), FlaggedVm::typeText)
                .column(messages.get("audit.column.amount"), FlaggedVm::amountText, ColumnOption.RIGHT)
                .placeholder(messages.get("audit.empty.flagged"), null);
        table.setItems(rows);
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }
}
