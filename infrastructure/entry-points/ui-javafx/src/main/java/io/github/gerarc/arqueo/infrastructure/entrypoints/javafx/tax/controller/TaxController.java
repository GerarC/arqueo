package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller;

import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper.TaxMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model.TaxTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.presenter.TaxPresenter;
import io.github.gerarc.arqueo.uikit.component.organism.ToolWindow;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.component.organism.model.ToolWindowTexts;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.constants.TaxControllerConstants.HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.constants.TaxControllerConstants.WIDTH;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * The "Tax" window: the filing conditions, the equity, the income, the simulation of form 210, the manual entries,
 * the parameters of the year, the document checklist and the warnings, with CSV and XLSX export. It is a working
 * report, not tax advice and not the official form. It does not block the main window. Each tab is its own class;
 * this one wires them to the shell, the year and the report.
 */
public final class TaxController {

    private final Messages messages;
    private final TaxMapper mapper;
    private final TaxPresenter presenter;
    private final ToolWindow window;
    private final Spinner<Integer> year = new Spinner<>(2000, 2100, LocalDate.now().getYear());
    private final CheckBox vat = new CheckBox();
    private final TaxReportTab reportTab;
    private final TaxEntriesTab entriesTab;
    private final TaxParametersTab parametersTab;
    private TaxReport report;

    public TaxController(Messages messages, TaxMapper mapper, TaxPresenter presenter, Supplier<Window> owner) {
        this.messages = messages;
        this.mapper = mapper;
        this.presenter = presenter;
        FramedWindowTexts buttons = new FramedWindowTexts(messages.get("window.minimize"),
                messages.get("window.maximize"), messages.get("window.restore"), messages.get("window.close"));
        this.window = new ToolWindow(new ToolWindowTexts(messages.get("tax.window.title"), buttons), owner, WIDTH,
                HEIGHT);
        TaxTabContext ctx = new TaxTabContext(messages, mapper, presenter, year::getValue, this::reload,
                this::showError, text -> window.toast(text, Tone.WARNING), text -> window.toast(text, Tone.SUCCESS));
        reportTab = new TaxReportTab(ctx);
        TaxCertificatesTab certificates = new TaxCertificatesTab(ctx, window::stage,
                chosen -> year.getValueFactory().setValue(chosen));
        entriesTab = new TaxEntriesTab(ctx, certificates.node());
        parametersTab = new TaxParametersTab(ctx, this::currentBrackets);
        year.setEditable(true);
        year.valueProperty().addListener((_, _, _) -> {
            entriesTab.leaveEdit();
            reload();
        });
        vat.setText(messages.get("tax.vat"));
        vat.setOnAction(_ -> reload());
        buildWindow();
    }

    /** Opens the window (or brings it to the front) and loads the report of the chosen year. */
    public void open() {
        window.open();
        reload();
    }

    private void buildWindow() {
        Label notice = new Label(messages.get("tax.notice"));
        notice.setWrapText(true);
        notice.getStyleClass().add("uk-muted");
        window.header(notice).header(topBar())
                .tab(messages.get("tax.section.filing"), reportTab.filing())
                .tab(messages.get("tax.section.equity"), reportTab.equity())
                .tab(messages.get("tax.section.income"), reportTab.income())
                .tab(messages.get("tax.section.simulation"), reportTab.simulation())
                .tab(messages.get("tax.section.entries"), entriesTab.node())
                .tab(messages.get("tax.section.parameters"), parametersTab.node())
                .tab(messages.get("tax.section.checklist"), reportTab.checklist())
                .tab(messages.get("tax.section.warnings"), reportTab.warnings());
    }

    private HBox topBar() {
        Button refresh = new Button(messages.get("tax.button.refresh"));
        refresh.setOnAction(_ -> reload());
        Button csv = new Button(messages.get("tax.button.exportCsv"));
        csv.setOnAction(_ -> export("csv", messages.get("tax.export.filterCsv")));
        Button xlsx = new Button(messages.get("tax.button.exportXlsx"));
        xlsx.setOnAction(_ -> export("xlsx", messages.get("tax.export.filterXlsx")));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(S, new Label(messages.get("tax.year")), year, vat, refresh, spacer, csv, xlsx);
        top.setAlignment(Pos.CENTER_LEFT);
        return top;
    }

    private List<TaxBracket> currentBrackets() {
        return report == null ? List.of() : report.parameters().brackets();
    }

    private void reload() {
        Integer chosen = year.getValue();
        if (!window.isShowing() || chosen == null) {
            return;
        }
        presenter.load(new TaxReportQuery(chosen, vat.isSelected()), this::show, this::showError);
    }

    private void show(TaxReport loaded) {
        this.report = loaded;
        reportTab.show(loaded);
        entriesTab.show(loaded);
        parametersTab.show(loaded);
    }

    private void export(String extension, String filterName) {
        if (report == null) {
            window.toast(messages.get("tax.export.nothing"), Tone.WARNING);
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle(messages.get("tax.export.title"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterName, "*." + extension));
        chooser.setInitialFileName(messages.get("tax.export.fileName", report.year()) + "." + extension);
        java.io.File chosen = chooser.showSaveDialog(window.stage());
        if (chosen == null) {
            return;
        }
        Path target = chosen.getName().toLowerCase(Locale.ROOT).endsWith("." + extension) ? chosen.toPath()
                : chosen.toPath().resolveSibling(chosen.getName() + "." + extension);
        Path shown = target.getFileName();
        presenter.export(mapper.export(report), target,
                () -> window.toast(messages.get("tax.export.done", shown.toString()), Tone.SUCCESS), this::showError);
    }

    private void showError(ErrorVm error) {
        window.toast(new CodeMessages(messages).describe(error.code(), error.params()), Tone.DANGER);
    }
}
