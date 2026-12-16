package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller;

import io.github.gerarc.arqueo.uikit.component.atom.SectionTitle;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.tax.model.ParameterStatus;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxParameterCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.component.BracketsEditor;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.component.TrmEditor;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model.TaxTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.TaxNumbers;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.ParameterVm;
import io.github.gerarc.arqueo.uikit.component.molecule.ButtonGroup;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * The parameters tab of the tax window: the numeric values of the year, the income-tax table and the exchange rates,
 * each editable in place. The window tells it when a new report arrives.
 */
final class TaxParametersTab {

    private final TaxTabContext ctx;
    private final DataTable<ParameterVm> parameters = new DataTable<>();
    private final BracketsEditor brackets;
    private final TrmEditor trm;

    TaxParametersTab(TaxTabContext ctx, Supplier<List<TaxBracket>> currentBrackets) {
        this.ctx = ctx;
        this.brackets = new BracketsEditor(ctx, currentBrackets);
        this.trm = new TrmEditor(ctx);
    }

    void show(TaxReport loaded) {
        parameters.setItems(ctx.mapper().parameters(loaded.parameters()));
        brackets.show(loaded);
        trm.show(loaded);
    }

    Node node() {
        var m = ctx.messages();
        Label folder = new MutedLabel(m.get("tax.parameters.folder", ctx.presenter().folder().toString()), true);
        // Three sub-tabs so that no panel is lost below the fold on a small window.
        TabPane inner = new TabPane(
                padded(new Tab(m.get("tax.parameters.tabValues"), valuesPanel())),
                padded(new Tab(m.get("tax.parameters.tabTable"), brackets.node())),
                padded(new Tab(m.get("tax.parameters.tabTrm"), trm.node())));
        inner.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(inner, Priority.ALWAYS);
        VBox box = new VBox(S, folder, inner);
        box.setPadding(new Insets(M, 0, 0, 0));
        return box;
    }

    private static Tab padded(Tab tab) {
        ((Region) tab.getContent()).setPadding(new Insets(M, 0, 0, 0));
        return tab;
    }

    private Node valuesPanel() {
        var m = ctx.messages();
        parameters.column(m.get("tax.parameters.name"), ParameterVm::name)
                .column(m.get("tax.parameters.value"), ParameterVm::valueText, ColumnOption.RIGHT)
                .column(m.get("tax.parameters.status"), ParameterVm::statusText)
                .placeholder(m.get("tax.parameters.empty"), "");
        TextField value = new TextField();
        value.setPromptText(m.get("tax.parameters.value"));
        ComboBox<ParameterStatus> status = new ComboBox<>();
        status.getItems().addAll(ParameterStatus.CONFIRMED, ParameterStatus.UNCONFIRMED);
        status.setValue(ParameterStatus.CONFIRMED);
        status.setConverter(new StringConverter<>() {
            @Override
            public String toString(ParameterStatus item) {
                return item == null ? "" : ctx.mapper().statusLabel(item);
            }

            @Override
            public ParameterStatus fromString(String text) {
                return null;
            }
        });
        Button save = new Button(m.get("tax.parameters.save"));
        Button empty = new Button(m.get("tax.parameters.empty.button"));
        for (Button button : List.of(save, empty)) {
            button.disableProperty().bind(parameters.selectedProperty().isNull());
        }
        save.setOnAction(_ -> saveParameter(value, status.getValue(), false));
        empty.setOnAction(_ -> saveParameter(value, status.getValue(), true));
        HBox form = new HBox(S, value, status, new ButtonGroup(save, empty));
        form.setAlignment(Pos.CENTER_LEFT);
        Label title = new SectionTitle(m.get("tax.parameters.title"));
        VBox numeric = new VBox(S, title, form, parameters);
        VBox.setVgrow(parameters, Priority.ALWAYS);
        VBox.setVgrow(numeric, Priority.ALWAYS);
        return numeric;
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
            ctx.warn().accept(ctx.messages().get("tax.error.input"));
            return;
        }
        ctx.presenter().setParameter(new SetTaxParameterCommand(ctx.year().getAsInt(), row.key(), parsed,
                emptyIt ? ParameterStatus.EMPTY : status), () -> {
                    value.clear();
                    ctx.reload().run();
                }, ctx.onError());
    }
}
