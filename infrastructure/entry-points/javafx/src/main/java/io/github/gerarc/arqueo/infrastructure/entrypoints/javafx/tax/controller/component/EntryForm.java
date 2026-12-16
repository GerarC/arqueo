package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.component;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.taxentry.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.taxentry.model.UpdateTaxEntryCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model.TaxTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.TaxNumbers;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.TaxEntryVm;
import io.github.gerarc.arqueo.uikit.component.molecule.FormRow;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Locale;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.constants.TaxControllerConstants.FORM_WIDTH;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The form to add a manual entry or, once a row is chosen, to change it. */
public final class EntryForm {

    private final TaxTabContext ctx;
    private final ComboBox<TaxEntryBlock> blockBox = new ComboBox<>();
    private final Label blockHint = new Label();
    private final TextField concept = new TextField();
    private final TextField amount = new TextField();
    private final TextField currency = new TextField("COP");
    private final TextField reference = new TextField();
    private final Button submit = new Button();
    private final Button cancelEdit = new Button();
    private UUID editingId;

    public EntryForm(TaxTabContext ctx) {
        this.ctx = ctx;
    }

    /** The form, with the extra nodes (certificate buttons) below its buttons. */
    public Node node(Node... extras) {
        var m = ctx.messages();
        HBox.setHgrow(amount, Priority.ALWAYS);
        currency.setPrefColumnCount(5);
        blockBox.setMaxWidth(Double.MAX_VALUE);
        initBlockBox();
        submit.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(submit, Priority.ALWAYS);
        submit.setOnAction(_ -> submitEntry());
        cancelEdit.setText(m.get("tax.entries.cancel"));
        cancelEdit.setOnAction(_ -> leaveEdit());
        VBox form = new VBox(S, new FormRow(m.get("tax.entries.block"), blockBox), blockHint,
                new FormRow(m.get("tax.entries.concept"), concept),
                new FormRow(m.get("tax.entries.amount"), new HBox(S, amount, currency)),
                new FormRow(m.get("tax.entries.reference"), reference), new HBox(S, submit, cancelEdit));
        form.getChildren().addAll(extras);
        form.setPrefWidth(FORM_WIDTH);
        form.setMinWidth(FORM_WIDTH);
        form.setPadding(new Insets(0, S, 0, 0));
        refreshState();
        return form;
    }

    public UUID editingId() {
        return editingId;
    }

    /** Fills the form with the row and goes into edit mode. */
    public void edit(TaxEntryVm row) {
        var entry = row.entry();
        editingId = entry.id();
        blockBox.setValue(entry.block());
        concept.setText(entry.concept());
        amount.setText(entry.amount().amount().toPlainString());
        currency.setText(entry.amount().currency().getCurrencyCode());
        reference.setText(entry.reference());
        refreshState();
        concept.requestFocus();
    }

    /** Clears the form and leaves edit mode. */
    public void leaveEdit() {
        editingId = null;
        concept.clear();
        amount.clear();
        reference.clear();
        currency.setText("COP");
        refreshState();
    }

    private void initBlockBox() {
        blockBox.getItems().addAll(TaxEntryBlock.values());
        blockBox.setValue(TaxEntryBlock.LABOR_INCOME);
        blockBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(TaxEntryBlock value) {
                return value == null ? "" : ctx.mapper().blockLabel(value);
            }

            @Override
            public TaxEntryBlock fromString(String text) {
                return null;
            }
        });
        blockHint.setWrapText(true);
        blockHint.getStyleClass().add("uk-muted");
        blockBox.valueProperty().addListener((_, _, block) -> blockHint.setText(hint(block)));
        blockHint.setText(hint(blockBox.getValue()));
    }

    private String hint(TaxEntryBlock block) {
        return block == null ? "" : ctx.mapper().blockHint(block);
    }

    private void refreshState() {
        boolean editing = editingId != null;
        submit.setText(ctx.messages().get(editing ? "tax.entries.save" : "tax.entries.add"));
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
            ctx.warn().accept(ctx.messages().get("tax.error.input"));
            return;
        }
        Money money = new Money(value, code);
        Runnable done = () -> {
            leaveEdit();
            ctx.reload().run();
        };
        int year = ctx.year().getAsInt();
        if (editingId == null) {
            ctx.presenter().addEntry(new AddTaxEntryCommand(year, blockBox.getValue(), concept.getText(), money,
                    reference.getText()), done, ctx.onError());
        } else {
            ctx.presenter().updateEntry(new UpdateTaxEntryCommand(editingId, year, blockBox.getValue(),
                    concept.getText(), money, reference.getText()), done, ctx.onError());
        }
    }
}
