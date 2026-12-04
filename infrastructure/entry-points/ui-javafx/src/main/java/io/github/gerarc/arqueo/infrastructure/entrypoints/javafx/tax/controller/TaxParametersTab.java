package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller;

import io.github.gerarc.arqueo.domain.tax.model.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper.TaxMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.presenter.TaxPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.TaxNumbers;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.*;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

/**
 * The parameters tab of the tax window: the numeric values of the year, the income-tax table and the exchange rates,
 * each editable in place. It owns its three tables; the window tells it when a new report arrives.
 */
final class TaxParametersTab {

    private final Messages messages;
    private final TaxMapper mapper;
    private final TaxPresenter presenter;
    private final IntSupplier year;
    private final Supplier<List<TaxBracket>> currentBrackets;
    private final Runnable reload;
    private final Consumer<ErrorVm> onError;
    private final Consumer<String> warn;
    private final DataTable<ParameterVm> parameters = new DataTable<>();
    private final DataTable<BracketVm> brackets = new DataTable<>();
    private final DataTable<TrmVm> trm = new DataTable<>();

    TaxParametersTab(Messages messages, TaxMapper mapper, TaxPresenter presenter, IntSupplier year,
            Supplier<List<TaxBracket>> currentBrackets, Runnable reload, Consumer<ErrorVm> onError,
            Consumer<String> warn) {
        this.messages = messages;
        this.mapper = mapper;
        this.presenter = presenter;
        this.year = year;
        this.currentBrackets = currentBrackets;
        this.reload = reload;
        this.onError = onError;
        this.warn = warn;
    }

    void show(TaxReport loaded) {
        parameters.setItems(mapper.parameters(loaded.parameters()));
        brackets.setItems(mapper.brackets(loaded.parameters()));
        trm.setItems(mapper.trm(loaded.parameters()));
    }

    Node node() {
        Label folder = new Label(messages.get("tax.parameters.folder", presenter.folder().toString()));
        folder.setWrapText(true);
        folder.getStyleClass().add("uk-muted");

        parameters.column(messages.get("tax.parameters.name"), ParameterVm::name)
                .column(messages.get("tax.parameters.value"), ParameterVm::valueText, ColumnOption.RIGHT)
                .column(messages.get("tax.parameters.status"), ParameterVm::statusText)
                .placeholder(messages.get("tax.parameters.empty"), "");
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
        VBox numeric = new VBox(6, sectionTitle("tax.parameters.title"), form, parameters);
        VBox.setVgrow(parameters, Priority.ALWAYS);
        VBox.setVgrow(numeric, Priority.ALWAYS);

        // Three sub-tabs so that no panel is lost below the fold on a small window.
        Node bracketsNode = bracketsPanel();
        Node trmNode = trmPanel();
        bracketsNode.setStyle("-fx-padding: 10 0 0 0;");
        trmNode.setStyle("-fx-padding: 10 0 0 0;");
        numeric.setStyle("-fx-padding: 10 0 0 0;");
        TabPane inner = new TabPane(
                new Tab(messages.get("tax.parameters.tabValues"), numeric),
                new Tab(messages.get("tax.parameters.tabTable"), bracketsNode),
                new Tab(messages.get("tax.parameters.tabTrm"), trmNode));
        inner.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(inner, Priority.ALWAYS);
        VBox box = new VBox(8, folder, inner);
        box.setPadding(new Insets(10, 0, 0, 0));
        return box;
    }

    private Label sectionTitle(String key) {
        Label title = new Label(messages.get(key));
        title.getStyleClass().add("uk-section-title");
        return title;
    }

    private void saveParameter(TextField value, ParameterStatus status, boolean emptyIt) {
        ParameterVm row = parameters.selectedProperty().get();
        if (row == null) {
            return;
        }
        Optional<BigDecimal> parsed;
        try {
            parsed = emptyIt ? Optional.empty() : Optional.of(TaxNumbers.parse(value.getText()));
        } catch (NumberFormatException e) {
            warn.accept(messages.get("tax.error.input"));
            return;
        }
        presenter.setParameter(new SetTaxParameterCommand(year.getAsInt(), row.key(), parsed,
                emptyIt ? ParameterStatus.EMPTY : status), () -> {
                    value.clear();
                    reload.run();
                }, onError);
    }

    /** The income-tax table (art. 241): one row per bracket, with the UVT where it starts and its marginal rate. */
    private Node bracketsPanel() {
        brackets.column(messages.get("tax.brackets.from"), BracketVm::fromText, ColumnOption.RIGHT)
                .column(messages.get("tax.brackets.rate"), BracketVm::rateText, ColumnOption.RIGHT)
                .placeholder(messages.get("tax.brackets.empty"), "");
        TextField from = new TextField();
        from.setPromptText(messages.get("tax.brackets.from"));
        TextField rate = new TextField();
        rate.setPromptText(messages.get("tax.brackets.rate"));
        Button add = new Button(messages.get("tax.brackets.add"));
        add.setOnAction(event -> {
            try {
                TaxBracket row = new TaxBracket(TaxNumbers.parse(from.getText()), TaxNumbers.parse(rate.getText()));
                List<TaxBracket> next = new ArrayList<>(currentBrackets.get());
                next.removeIf(existing -> existing.fromUvt().compareTo(row.fromUvt()) == 0);
                next.add(row);
                presenter.setBrackets(new SetTaxBracketsCommand(year.getAsInt(), next), () -> {
                    from.clear();
                    rate.clear();
                    reload.run();
                }, onError);
            } catch (NumberFormatException e) {
                warn.accept(messages.get("tax.error.input"));
            }
        });
        Button delete = new Button(messages.get("tax.brackets.delete"));
        delete.disableProperty().bind(brackets.selectedProperty().isNull());
        delete.setOnAction(event -> {
            BracketVm selected = brackets.selectedProperty().get();
            List<TaxBracket> next = new ArrayList<>(currentBrackets.get());
            next.remove(selected.bracket());
            presenter.setBrackets(new SetTaxBracketsCommand(year.getAsInt(), next), reload, onError);
        });
        brackets.selectedProperty().addListener((observable, before, row) -> {
            if (row != null) {
                from.setText(row.fromText());
                rate.setText(row.bracket().marginalPercent().toPlainString());
            }
        });
        Label help = new Label(messages.get("tax.brackets.help"));
        help.setWrapText(true);
        help.getStyleClass().add("uk-muted");
        Button suggest = new Button(messages.get("tax.brackets.suggest"));
        suggest.setOnAction(event -> presenter.loadSuggestedBrackets(year.getAsInt(), reload, onError));
        HBox form = new HBox(8, from, rate, add, delete);
        form.setAlignment(Pos.CENTER_LEFT);
        VBox panel = new VBox(6, sectionTitle("tax.brackets.title"), help, suggest, form, brackets);
        VBox.setVgrow(brackets, Priority.ALWAYS);
        HBox.setHgrow(panel, Priority.ALWAYS);
        return panel;
    }

    /** The exchange rate (TRM) of 31 December of each foreign currency. */
    private Node trmPanel() {
        trm.column(messages.get("tax.trm.currency"), TrmVm::currencyText)
                .column(messages.get("tax.trm.rate"), TrmVm::rateText, ColumnOption.RIGHT)
                .placeholder(messages.get("tax.trm.empty"), "");
        TextField code = new TextField();
        code.setPromptText(messages.get("tax.trm.currency"));
        code.setPrefColumnCount(5);
        TextField rate = new TextField();
        rate.setPromptText(messages.get("tax.trm.rate"));
        Button save = new Button(messages.get("tax.trm.save"));
        save.setOnAction(event -> {
            try {
                Currency currencyCode = Currency.getInstance(code.getText().strip().toUpperCase(Locale.ROOT));
                presenter.setTrm(new SetTrmCommand(year.getAsInt(), currencyCode, Optional.of(TaxNumbers.parse(rate.getText()))),
                        () -> {
                            code.clear();
                            rate.clear();
                            reload.run();
                        }, onError);
            } catch (RuntimeException e) {
                warn.accept(messages.get("tax.error.input"));
            }
        });
        Button delete = new Button(messages.get("tax.trm.delete"));
        delete.disableProperty().bind(trm.selectedProperty().isNull());
        delete.setOnAction(event -> presenter.setTrm(new SetTrmCommand(year.getAsInt(),
                trm.selectedProperty().get().currency(), Optional.empty()), reload, onError));
        trm.selectedProperty().addListener((observable, before, row) -> {
            if (row != null) {
                code.setText(row.currencyText());
                rate.setText(row.rate().toPlainString());
            }
        });
        Label help = new Label(messages.get("tax.trm.help"));
        help.setWrapText(true);
        help.getStyleClass().add("uk-muted");
        HBox form = new HBox(8, code, rate, save, delete);
        form.setAlignment(Pos.CENTER_LEFT);
        VBox panel = new VBox(6, sectionTitle("tax.trm.title"), help, form, trm);
        VBox.setVgrow(trm, Priority.ALWAYS);
        HBox.setHgrow(panel, Priority.ALWAYS);
        return panel;
    }
}
