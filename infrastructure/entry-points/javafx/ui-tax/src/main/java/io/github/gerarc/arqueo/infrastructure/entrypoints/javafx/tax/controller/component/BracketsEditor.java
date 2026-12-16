package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.component;

import io.github.gerarc.arqueo.uikit.component.atom.SectionTitle;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model.TaxTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.TaxNumbers;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.BracketVm;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxBracketsCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.uikit.component.organism.EditableList;
import io.github.gerarc.arqueo.uikit.component.organism.model.EditableListTexts;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The income-tax table (art. 241): one row per bracket, with the UVT where it starts and its marginal rate. */
public final class BracketsEditor {

    private final TaxTabContext ctx;
    private final Supplier<List<TaxBracket>> current;
    private final EditableList<BracketVm> list;
    private final TextField from = new TextField();
    private final TextField rate = new TextField();

    public BracketsEditor(TaxTabContext ctx, Supplier<List<TaxBracket>> current) {
        this.ctx = ctx;
        this.current = current;
        var m = ctx.messages();
        list = new EditableList<BracketVm>(row -> row.fromText() + "  ->  " + row.rateText(),
                new EditableListTexts(m.get("tax.brackets.add"), null, m.get("tax.brackets.delete"), null, null,
                        m.get("tax.brackets.empty")))
                .onAdd(this::add).onDelete(this::delete);
        list.selected().addListener((_, _, row) -> {
            if (row != null) {
                from.setText(row.fromText());
                rate.setText(row.bracket().marginalPercent().toPlainString());
            }
        });
    }

    public void show(TaxReport loaded) {
        list.setItems(ctx.mapper().brackets(loaded.parameters()));
    }

    public Node node() {
        var m = ctx.messages();
        from.setPromptText(m.get("tax.brackets.from"));
        rate.setPromptText(m.get("tax.brackets.rate"));
        Label title = new SectionTitle(m.get("tax.brackets.title"));
        Label help = new MutedLabel(m.get("tax.brackets.help"), true);
        Button suggest = new Button(m.get("tax.brackets.suggest"));
        suggest.setOnAction(_ -> ctx.presenter().loadSuggestedBrackets(ctx.year().getAsInt(), ctx.reload(),
                ctx.onError()));
        HBox form = new HBox(S, from, rate);
        form.setAlignment(Pos.CENTER_LEFT);
        VBox panel = new VBox(S, title, help, suggest, form, list);
        VBox.setVgrow(list, Priority.ALWAYS);
        HBox.setHgrow(panel, Priority.ALWAYS);
        return panel;
    }

    private void add() {
        try {
            TaxBracket row = new TaxBracket(TaxNumbers.parse(from.getText()), TaxNumbers.parse(rate.getText()));
            List<TaxBracket> next = new ArrayList<>(current.get());
            next.removeIf(existing -> existing.fromUvt().compareTo(row.fromUvt()) == 0);
            next.add(row);
            save(next, () -> {
                from.clear();
                rate.clear();
                ctx.reload().run();
            });
        } catch (NumberFormatException e) {
            ctx.warn().accept(ctx.messages().get("tax.error.input"));
        }
    }

    private void delete(BracketVm selected) {
        List<TaxBracket> next = new ArrayList<>(current.get());
        next.remove(selected.bracket());
        save(next, ctx.reload());
    }

    private void save(List<TaxBracket> next, Runnable done) {
        ctx.presenter().setBrackets(new SetTaxBracketsCommand(ctx.year().getAsInt(), next), done, ctx.onError());
    }
}
