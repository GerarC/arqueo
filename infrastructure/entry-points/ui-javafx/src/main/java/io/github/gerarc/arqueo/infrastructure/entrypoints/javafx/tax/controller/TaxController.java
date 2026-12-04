package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.tax.model.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper.TaxMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.presenter.TaxPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.TaxNumbers;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.*;
import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.uikit.component.organism.FramedWindow;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.constants.TaxControllerConstants.*;

/**
 * The "Tax" window: the filing conditions, the equity, the income, the simulation of form 210, the manual entries,
 * the parameters of the year (numeric values, income-tax table and exchange rates, all editable here and kept in the
 * year's file), the document checklist and the warnings, with CSV and XLSX export. It is a working report, not tax
 * advice and not the official form. It does not block the main window.
 */
public final class TaxController {

    private final Messages messages;
    private final TaxMapper mapper;
    private final TaxPresenter presenter;
    private final Supplier<Window> owner;

    private final DataTable<TaxRowVm> filing = new DataTable<>();
    private final DataTable<TaxRowVm> equity = new DataTable<>();
    private final DataTable<TaxRowVm> income = new DataTable<>();
    private final DataTable<TaxRowVm> simulation = new DataTable<>();
    private final DataTable<TaxRowVm> checklist = new DataTable<>();
    private final DataTable<TaxRowVm> warnings = new DataTable<>();
    private final DataTable<TaxEntryVm> entries = new DataTable<>();
    private final Spinner<Integer> year = new Spinner<>(2000, 2100, LocalDate.now().getYear());
    private final CheckBox vat = new CheckBox();
    private final ToastHost toasts = new ToastHost();

    // entry form
    private final ComboBox<TaxEntryBlock> blockBox = new ComboBox<>();
    private final Label blockHint = new Label();
    private final TextField concept = new TextField();
    private final TextField amount = new TextField();
    private final TextField currency = new TextField("COP");
    private final TextField reference = new TextField();
    private final Button submit = new Button();
    private final Button cancelEdit = new Button();
    private UUID editingId;

    private final TaxParametersTab parametersTab;
    private Stage stage;
    private TaxReport report;

    public TaxController(Messages messages, TaxMapper mapper, TaxPresenter presenter, Supplier<Window> owner) {
        this.messages = messages;
        this.mapper = mapper;
        this.presenter = presenter;
        this.owner = owner;
        this.parametersTab = new TaxParametersTab(messages, mapper, presenter, year::getValue, this::currentBrackets,
                this::reload, this::showError, text -> toasts.show(text, Tone.WARNING));
        year.setEditable(true);
        year.valueProperty().addListener((observable, before, after) -> {
            leaveEdit();
            reload();
        });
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

    // ----------------------------------------------------------------------------------------------- the window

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
                new Tab(messages.get("tax.section.parameters"), parametersTab.node()),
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
        Scene scene = new Scene(FramedWindow.frame(created, created.getTitle(), root,
                new FramedWindowTexts(messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close"))), WIDTH, HEIGHT);
        Theme.apply(scene);
        created.setScene(scene);
        return created;
    }

    // ----------------------------------------------------------------------------------------------- entries tab

    /** A form on the left, the entries on the right; a double click on an entry edits it. */
    private Node entriesTab() {
        entries.column(messages.get("tax.entries.block"), TaxEntryVm::blockText)
                .column(messages.get("tax.entries.concept"), row -> row.entry().concept())
                .column(messages.get("tax.entries.amount"), TaxEntryVm::amountText, ColumnOption.RIGHT)
                .column(messages.get("tax.entries.reference"), row -> row.entry().reference())
                .placeholder(messages.get("tax.entries.empty"), messages.get("tax.entries.hint"));
        entries.tableView().setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                selectedEntry().ifPresent(this::startEdit);
            }
        });

        blockBox.getItems().addAll(TaxEntryBlock.values());
        blockBox.setValue(TaxEntryBlock.LABOR_INCOME);
        blockBox.setMaxWidth(Double.MAX_VALUE);
        blockBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(TaxEntryBlock value) {
                return value == null ? "" : mapper.blockLabel(value);
            }

            @Override
            public TaxEntryBlock fromString(String text) {
                return null;
            }
        });
        blockHint.setWrapText(true);
        blockHint.getStyleClass().add("uk-muted");
        blockBox.valueProperty().addListener((observable, before, after) -> showBlockHint());
        showBlockHint();
        currency.setPrefColumnCount(5);
        submit.setDefaultButton(false);
        submit.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(submit, Priority.ALWAYS);
        submit.setOnAction(event -> submitEntry());
        cancelEdit.setText(messages.get("tax.entries.cancel"));
        cancelEdit.setOnAction(event -> leaveEdit());
        refreshFormState();

        Button import220 = new Button(messages.get("tax.entries.import220"));
        import220.setMaxWidth(Double.MAX_VALUE);
        import220.setOnAction(event -> importCertificate());
        Button form220 = new Button(messages.get("tax.entries.form220"));
        form220.setMaxWidth(Double.MAX_VALUE);
        form220.setOnAction(event -> loadForm220());

        VBox form = new VBox(6,
                fieldLabel("tax.entries.block"), blockBox, blockHint,
                fieldLabel("tax.entries.concept"), concept,
                fieldLabel("tax.entries.amount"), new HBox(8, amount, currency),
                fieldLabel("tax.entries.reference"), reference,
                new HBox(8, submit, cancelEdit),
                new Label(""), import220, form220);
        HBox.setHgrow(amount, Priority.ALWAYS);
        form.setPrefWidth(FORM_WIDTH);
        form.setMinWidth(FORM_WIDTH);
        form.setPadding(new Insets(0, 8, 0, 0));

        Label help = new Label(messages.get("tax.entries.help"));
        help.setWrapText(true);
        help.getStyleClass().add("uk-muted");
        Button edit = new Button(messages.get("tax.entries.edit"));
        edit.disableProperty().bind(entries.selectedProperty().isNull());
        edit.setOnAction(event -> selectedEntry().ifPresent(this::startEdit));
        Button delete = new Button(messages.get("tax.entries.delete"));
        delete.disableProperty().bind(entries.selectedProperty().isNull());
        delete.setOnAction(event -> selectedEntry().ifPresent(row -> {
            if (row.entry().id().equals(editingId)) {
                leaveEdit();
            }
            presenter.removeEntry(row.entry().id(), this::reload, this::showError);
        }));
        VBox list = new VBox(8, help, entries, new HBox(8, edit, delete));
        VBox.setVgrow(entries, Priority.ALWAYS);
        HBox.setHgrow(list, Priority.ALWAYS);

        HBox box = new HBox(12, form, list);
        box.setPadding(new Insets(10, 0, 0, 0));
        return box;
    }

    private Label fieldLabel(String key) {
        Label label = new Label(messages.get(key));
        label.getStyleClass().add("uk-muted");
        return label;
    }

    private void showBlockHint() {
        TaxEntryBlock block = blockBox.getValue();
        blockHint.setText(block == null ? "" : mapper.blockHint(block));
    }

    private Optional<TaxEntryVm> selectedEntry() {
        return Optional.ofNullable(entries.selectedProperty().get());
    }

    private void startEdit(TaxEntryVm row) {
        var entry = row.entry();
        editingId = entry.id();
        blockBox.setValue(entry.block());
        concept.setText(entry.concept());
        amount.setText(entry.amount().amount().toPlainString());
        currency.setText(entry.amount().currency().getCurrencyCode());
        reference.setText(entry.reference());
        refreshFormState();
        concept.requestFocus();
    }

    private void leaveEdit() {
        editingId = null;
        concept.clear();
        amount.clear();
        reference.clear();
        currency.setText("COP");
        refreshFormState();
    }

    private void refreshFormState() {
        boolean editing = editingId != null;
        submit.setText(messages.get(editing ? "tax.entries.save" : "tax.entries.add"));
        cancelEdit.setVisible(editing);
        cancelEdit.setManaged(editing);
    }

    private void submitEntry() {
        BigDecimal value;
        Currency code;
        try {
            value = TaxNumbers.parse(amount.getText());
            code = Currency.getInstance(currency.getText().strip().toUpperCase(Locale.ROOT));
        } catch (RuntimeException e) {
            toasts.show(messages.get("tax.error.input"), Tone.WARNING);
            return;
        }
        Money money = new Money(value, code);
        Runnable done = () -> {
            leaveEdit();
            reload();
        };
        if (editingId == null) {
            presenter.addEntry(new AddTaxEntryCommand(year.getValue(), blockBox.getValue(), concept.getText(), money,
                    reference.getText()), done, this::showError);
        } else {
            presenter.updateEntry(new UpdateTaxEntryCommand(editingId, year.getValue(), blockBox.getValue(),
                    concept.getText(), money, reference.getText()), done, this::showError);
        }
    }

    /** Reads a form 220 PDF, stores its figures as entries and moves the window to the year it certifies. */
    private void importCertificate() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(messages.get("tax.import220.title"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(messages.get("tax.import220.filter"), "*.pdf"));
        java.io.File chosen = chooser.showOpenDialog(stage);
        if (chosen == null) {
            return;
        }
        presenter.importCertificate(chosen.toPath(), result -> {
            toasts.show(messages.get("tax.import220.done", result.entries(), result.year()), Tone.SUCCESS);
            if (year.getValue() != result.year()) {
                year.getValueFactory().setValue(result.year());
            } else {
                reload();
            }
        }, this::showError);
    }

    /** Asks for the figures of the employer certificate (form 220) and adds each one as an entry. */
    private void loadForm220() {
        String[] labelKeys = {"tax.form220.gross", "tax.form220.health", "tax.form220.pension",
                "tax.form220.voluntary", "tax.form220.withholding"};
        TaxEntryBlock[] blocks = {TaxEntryBlock.LABOR_INCOME, TaxEntryBlock.MANDATORY_HEALTH,
                TaxEntryBlock.MANDATORY_PENSION, TaxEntryBlock.VOLUNTARY_PENSION_AFC, TaxEntryBlock.LABOR_WITHHOLDING};
        TextField[] fields = new TextField[labelKeys.length];
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12));
        Label help = new Label(messages.get("tax.form220.help"));
        help.setWrapText(true);
        help.setMaxWidth(440);
        help.getStyleClass().add("uk-muted");
        grid.add(help, 0, 0, 2, 1);
        for (int i = 0; i < labelKeys.length; i++) {
            fields[i] = new TextField();
            fields[i].setPromptText("0");
            grid.add(new Label(messages.get(labelKeys[i])), 0, i + 1);
            grid.add(fields[i], 1, i + 1);
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle(messages.get("tax.form220.title"));
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().sceneProperty().addListener((observable, before, scene) -> {
            if (scene != null) {
                Theme.apply(scene);
            }
        });
        DialogFrame.undecorate(dialog);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        List<AddTaxEntryCommand> commands = new ArrayList<>();
        Money zero = new Money(BigDecimal.ZERO, Currency.getInstance("COP"));
        try {
            for (int i = 0; i < labelKeys.length; i++) {
                if (fields[i].getText().isBlank()) {
                    continue;
                }
                BigDecimal value = TaxNumbers.parse(fields[i].getText());
                if (value.signum() != 0) {
                    commands.add(new AddTaxEntryCommand(year.getValue(), blocks[i], messages.get("tax.form220.concept"),
                            new Money(value, zero.currency()), messages.get("tax.form220.concept")));
                }
            }
        } catch (NumberFormatException e) {
            toasts.show(messages.get("tax.error.input"), Tone.WARNING);
            return;
        }
        if (commands.isEmpty()) {
            toasts.show(messages.get("tax.error.nothingToAdd"), Tone.WARNING);
            return;
        }
        presenter.addEntries(commands, this::reload, this::showError);
    }

    private List<TaxBracket> currentBrackets() {
        return report == null ? List.of() : report.parameters().brackets();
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
        parametersTab.show(loaded);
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
