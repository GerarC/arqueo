package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.tax.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.tax.model.ParameterStatus;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxParameterCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper.TaxMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.presenter.TaxPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.ParameterVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.TaxEntryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.TaxRowVm;
import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import io.github.gerarc.arqueo.uikit.component.organism.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

/**
 * The "Tax" window: the filing conditions, the equity, the income, the simulation of form 210, the manual entries,
 * the parameters of the year, the document checklist and the warnings, with CSV and XLSX export. It is a working
 * report, not tax advice and not the official form. It does not block the main window.
 */
public final class TaxController {

    private static final double WIDTH = 1000;
    private static final double HEIGHT = 620;

    private final Messages messages;
    private final TaxMapper mapper;
    private final TaxPresenter presenter;
    private final Supplier<Window> owner;

    private final DataTable<TaxRowVm> filing = table();
    private final DataTable<TaxRowVm> equity = table();
    private final DataTable<TaxRowVm> income = table();
    private final DataTable<TaxRowVm> simulation = table();
    private final DataTable<TaxRowVm> checklist = table();
    private final DataTable<TaxRowVm> warnings = table();
    private final DataTable<TaxEntryVm> entries = new DataTable<>();
    private final DataTable<ParameterVm> parameters = new DataTable<>();
    private final Spinner<Integer> year = new Spinner<>(2000, 2100, LocalDate.now().getYear());
    private final CheckBox vat = new CheckBox();
    private final ToastHost toasts = new ToastHost();
    private Stage stage;
    private TaxReport report;

    public TaxController(Messages messages, TaxMapper mapper, TaxPresenter presenter, Supplier<Window> owner) {
        this.messages = messages;
        this.mapper = mapper;
        this.presenter = presenter;
        this.owner = owner;
        entries.column(messages.get("tax.entries.block"), TaxEntryVm::blockText)
                .column(messages.get("tax.entries.concept"), TaxEntryVm::concept)
                .column(messages.get("tax.entries.amount"), TaxEntryVm::amountText, ColumnOption.RIGHT)
                .column(messages.get("tax.entries.reference"), TaxEntryVm::reference)
                .placeholder(messages.get("tax.entries.empty"), messages.get("tax.entries.hint"));
        parameters.column(messages.get("tax.parameters.name"), ParameterVm::name)
                .column(messages.get("tax.parameters.value"), ParameterVm::valueText, ColumnOption.RIGHT)
                .column(messages.get("tax.parameters.status"), ParameterVm::statusText)
                .placeholder(messages.get("tax.parameters.empty"), "");
        year.setEditable(true);
        year.valueProperty().addListener((observable, before, after) -> reload());
        vat.setText(messages.get("tax.vat"));
        vat.setOnAction(event -> reload());
    }

    /** Opens the window (or brings it to the front) and loads the report of the chosen year. */
    public void open() {
        if (stage == null) {
            stage = buildStage();
        }
        stage.show();
        stage.toFront();
        reload();
    }

    private static DataTable<TaxRowVm> table() {
        return new DataTable<TaxRowVm>();
    }

    private Stage buildStage() {
        for (DataTable<TaxRowVm> rows : List.of(filing, equity, income, simulation)) {
            rows.column(messages.get("tax.column.item"), TaxRowVm::label)
                    .column(messages.get("tax.column.value"), TaxRowVm::value, ColumnOption.RIGHT)
                    .column(messages.get("tax.column.note"), TaxRowVm::note)
                    .placeholder(messages.get("tax.empty"), "");
        }
        for (DataTable<TaxRowVm> rows : List.of(checklist, warnings)) {
            rows.column(messages.get("tax.column.item"), TaxRowVm::label).placeholder(messages.get("tax.empty"), "");
        }
        Label notice = new Label(messages.get("tax.notice"));
        notice.setWrapText(true);
        notice.getStyleClass().add("uk-muted");
        Button refresh = new Button(messages.get("tax.button.refresh"));
        refresh.setOnAction(event -> reload());
        Button csv = new Button(messages.get("tax.button.exportCsv"));
        csv.setOnAction(event -> export("csv", messages.get("tax.export.filterCsv")));
        Button xlsx = new Button(messages.get("tax.button.exportXlsx"));
        xlsx.setOnAction(event -> export("xlsx", messages.get("tax.export.filterXlsx")));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(8, new Label(messages.get("tax.year")), year, vat, refresh, spacer, csv, xlsx);
        top.setAlignment(Pos.CENTER_LEFT);

        TabPane tabs = new TabPane(
                new Tab(messages.get("tax.section.filing"), filing),
                new Tab(messages.get("tax.section.equity"), equity),
                new Tab(messages.get("tax.section.income"), income),
                new Tab(messages.get("tax.section.simulation"), simulation),
                new Tab(messages.get("tax.section.entries"), entriesTab()),
                new Tab(messages.get("tax.section.parameters"), parametersTab()),
                new Tab(messages.get("tax.section.checklist"), checklist),
                new Tab(messages.get("tax.section.warnings"), warnings));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox content = new VBox(8, notice, top, tabs);
        content.setPadding(new Insets(12));
        VBox.setVgrow(tabs, Priority.ALWAYS);
        StackPane root = new StackPane(content, toasts);
        StackPane.setAlignment(toasts, Pos.BOTTOM_RIGHT);

        Stage created = new Stage();
        Window parent = owner.get();
        if (parent != null) {
            created.initOwner(parent);
        }
        created.setTitle(messages.get("tax.window.title"));
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        Theme.apply(scene);
        created.setScene(scene);
        return created;
    }

    // ----------------------------------------------------------------------------------------------- entries tab

    private Node entriesTab() {
        ComboBox<TaxEntryBlock> block = new ComboBox<>();
        block.getItems().addAll(TaxEntryBlock.values());
        block.setValue(TaxEntryBlock.LABOR_INCOME);
        block.setConverter(new StringConverter<>() {
            @Override
            public String toString(TaxEntryBlock value) {
                return value == null ? "" : mapper.blockLabel(value);
            }

            @Override
            public TaxEntryBlock fromString(String text) {
                return null;
            }
        });
        TextField concept = new TextField();
        concept.setPromptText(messages.get("tax.entries.concept"));
        TextField amount = new TextField();
        amount.setPromptText(messages.get("tax.entries.amount"));
        TextField currency = new TextField("COP");
        currency.setPrefColumnCount(4);
        TextField reference = new TextField();
        reference.setPromptText(messages.get("tax.entries.reference"));
        HBox.setHgrow(concept, Priority.ALWAYS);
        HBox.setHgrow(reference, Priority.ALWAYS);
        Button add = new Button(messages.get("tax.entries.add"));
        add.setOnAction(event -> addEntry(block.getValue(), concept, amount, currency, reference));
        Button delete = new Button(messages.get("tax.entries.delete"));
        delete.disableProperty().bind(entries.selectedProperty().isNull());
        delete.setOnAction(event -> Optional.ofNullable(entries.selectedProperty().get()).ifPresent(row ->
                presenter.removeEntry(row.id(), this::reload, this::showError)));
        HBox form = new HBox(8, block, concept, amount, currency, reference, add, delete);
        form.setAlignment(Pos.CENTER_LEFT);
        Label hint = new Label(messages.get("tax.entries.help"));
        hint.setWrapText(true);
        hint.getStyleClass().add("uk-muted");
        VBox box = new VBox(8, hint, form, entries);
        box.setPadding(new Insets(8, 0, 0, 0));
        VBox.setVgrow(entries, Priority.ALWAYS);
        return box;
    }

    private void addEntry(TaxEntryBlock block, TextField concept, TextField amount, TextField currency,
            TextField reference) {
        BigDecimal value;
        Currency code;
        try {
            value = new BigDecimal(amount.getText().strip().replace(',', '.'));
            code = Currency.getInstance(currency.getText().strip().toUpperCase(Locale.ROOT));
        } catch (RuntimeException e) {
            toasts.show(messages.get("tax.error.input"), Tone.WARNING);
            return;
        }
        presenter.addEntry(new AddTaxEntryCommand(year.getValue(), block, concept.getText(), new Money(value, code),
                reference.getText()), () -> {
                    concept.clear();
                    amount.clear();
                    reference.clear();
                    reload();
                }, this::showError);
    }

    // -------------------------------------------------------------------------------------------- parameters tab

    private Node parametersTab() {
        Label folder = new Label(messages.get("tax.parameters.folder", presenter.folder().toString()));
        folder.setWrapText(true);
        folder.getStyleClass().add("uk-muted");
        TextField value = new TextField();
        value.setPromptText(messages.get("tax.parameters.value"));
        ComboBox<ParameterStatus> status = new ComboBox<>();
        status.getItems().addAll(ParameterStatus.CONFIRMED, ParameterStatus.UNCONFIRMED);
        status.setValue(ParameterStatus.CONFIRMED);
        status.setConverter(new StringConverter<>() {
            @Override
            public String toString(ParameterStatus item) {
                return item == null ? "" : mapper.statusLabel(item);
            }

            @Override
            public ParameterStatus fromString(String text) {
                return null;
            }
        });
        Button save = new Button(messages.get("tax.parameters.save"));
        Button empty = new Button(messages.get("tax.parameters.empty.button"));
        for (Button button : List.of(save, empty)) {
            button.disableProperty().bind(parameters.selectedProperty().isNull());
        }
        save.setOnAction(event -> saveParameter(value, status.getValue(), false));
        empty.setOnAction(event -> saveParameter(value, status.getValue(), true));
        HBox form = new HBox(8, value, status, save, empty);
        form.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(8, folder, form, parameters);
        box.setPadding(new Insets(8, 0, 0, 0));
        VBox.setVgrow(parameters, Priority.ALWAYS);
        return box;
    }

    private void saveParameter(TextField value, ParameterStatus status, boolean emptyIt) {
        ParameterVm row = parameters.selectedProperty().get();
        if (row == null || row.key().isEmpty()) {
            toasts.show(messages.get("tax.parameters.editInFile"), Tone.WARNING);
            return;
        }
        Optional<BigDecimal> parsed;
        try {
            parsed = emptyIt ? Optional.empty() : Optional.of(new BigDecimal(value.getText().strip().replace(',', '.')));
        } catch (NumberFormatException e) {
            toasts.show(messages.get("tax.error.input"), Tone.WARNING);
            return;
        }
        presenter.setParameter(new SetTaxParameterCommand(year.getValue(), row.key().get(), parsed,
                emptyIt ? ParameterStatus.EMPTY : status), () -> {
                    value.clear();
                    reload();
                }, this::showError);
    }

    // ----------------------------------------------------------------------------------------------- load / export

    private void reload() {
        if (stage == null || !stage.isShowing()) {
            return;
        }
        Integer chosen = year.getValue();
        if (chosen == null) {
            return;
        }
        presenter.load(new TaxReportQuery(chosen, vat.isSelected()), this::show, this::showError);
    }

    private void show(TaxReport loaded) {
        this.report = loaded;
        filing.setItems(mapper.rows(mapper.filing(loaded)));
        equity.setItems(mapper.rows(mapper.equity(loaded.equity())));
        income.setItems(mapper.rows(mapper.income(loaded.income())));
        simulation.setItems(mapper.rows(mapper.simulation(loaded)));
        entries.setItems(mapper.entries(loaded.entries()));
        parameters.setItems(mapper.parameters(loaded.parameters()));
        checklist.setItems(mapper.rows(mapper.checklist(loaded.checklist())));
        warnings.setItems(mapper.rows(mapper.warnings(loaded.warnings())));
    }

    private void export(String extension, String filterName) {
        if (report == null) {
            toasts.show(messages.get("tax.export.nothing"), Tone.WARNING);
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle(messages.get("tax.export.title"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterName, "*." + extension));
        chooser.setInitialFileName(messages.get("tax.export.fileName", report.year()) + "." + extension);
        java.io.File chosen = chooser.showSaveDialog(stage);
        if (chosen == null) {
            return;
        }
        Path target = chosen.getName().toLowerCase(Locale.ROOT).endsWith("." + extension) ? chosen.toPath()
                : chosen.toPath().resolveSibling(chosen.getName() + "." + extension);
        Path shown = target.getFileName();
        presenter.export(mapper.export(report), target,
                () -> toasts.show(messages.get("tax.export.done", shown.toString()), Tone.SUCCESS), this::showError);
    }

    private void showError(ErrorVm error) {
        toasts.show(new CodeMessages(messages).describe(error.code(), error.params()), Tone.DANGER);
    }
}
