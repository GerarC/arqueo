package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.component;

import io.github.gerarc.arqueo.uikit.component.atom.SectionTitle;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model.TaxTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.TaxNumbers;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.TrmVm;
import io.github.gerarc.arqueo.domain.tax.model.SetTrmCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.uikit.component.organism.EditableList;
import io.github.gerarc.arqueo.uikit.component.organism.model.EditableListTexts;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Currency;
import java.util.Locale;
import java.util.Optional;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The exchange rate (TRM) of 31 December of each foreign currency. */
public final class TrmEditor {

    private final TaxTabContext ctx;
    private final EditableList<TrmVm> list;
    private final TextField code = new TextField();
    private final TextField rate = new TextField();

    public TrmEditor(TaxTabContext ctx) {
        this.ctx = ctx;
        var m = ctx.messages();
        list = new EditableList<TrmVm>(row -> row.currencyText() + "  ->  " + row.rateText(),
                new EditableListTexts(m.get("tax.trm.save"), null, m.get("tax.trm.delete"), null, null,
                        m.get("tax.trm.empty")))
                .onAdd(this::save).onDelete(row -> ctx.presenter().setTrm(
                        new SetTrmCommand(ctx.year().getAsInt(), row.currency(), Optional.empty()), ctx.reload(),
                        ctx.onError()));
        list.selected().addListener((_, _, row) -> {
            if (row != null) {
                code.setText(row.currencyText());
                rate.setText(row.rate().toPlainString());
            }
        });
    }

    public void show(TaxReport loaded) {
        list.setItems(ctx.mapper().trm(loaded.parameters()));
    }

    public Node node() {
        var m = ctx.messages();
        code.setPromptText(m.get("tax.trm.currency"));
        code.setPrefColumnCount(5);
        rate.setPromptText(m.get("tax.trm.rate"));
        Label title = new SectionTitle(m.get("tax.trm.title"));
        Label help = new MutedLabel(m.get("tax.trm.help"), true);
        HBox form = new HBox(S, code, rate);
        form.setAlignment(Pos.CENTER_LEFT);
        VBox panel = new VBox(S, title, help, form, list);
        VBox.setVgrow(list, Priority.ALWAYS);
        HBox.setHgrow(panel, Priority.ALWAYS);
        return panel;
    }

    private void save() {
        try {
            Currency currency = Currency.getInstance(code.getText().strip().toUpperCase(Locale.ROOT));
            ctx.presenter().setTrm(new SetTrmCommand(ctx.year().getAsInt(), currency,
                    Optional.of(TaxNumbers.parse(rate.getText()))), () -> {
                        code.clear();
                        rate.clear();
                        ctx.reload().run();
                    }, ctx.onError());
        } catch (RuntimeException e) {
            ctx.warn().accept(ctx.messages().get("tax.error.input"));
        }
    }
}
