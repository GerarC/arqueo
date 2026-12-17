package io.github.gerarc.arqueo.uikit.demo;

import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.DeltaChip;
import io.github.gerarc.arqueo.uikit.component.molecule.Figure;
import io.github.gerarc.arqueo.uikit.component.atom.StatusDot;
import io.github.gerarc.arqueo.uikit.component.molecule.ButtonGroup;
import io.github.gerarc.arqueo.uikit.component.molecule.FormRow;
import io.github.gerarc.arqueo.uikit.component.molecule.KeyValueRows;
import io.github.gerarc.arqueo.uikit.component.molecule.LoadingRow;
import io.github.gerarc.arqueo.uikit.component.molecule.PageHeader;
import io.github.gerarc.arqueo.uikit.component.molecule.Section;
import io.github.gerarc.arqueo.uikit.component.organism.StatefulPane;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;

import static io.github.gerarc.arqueo.uikit.demo.utils.constants.KitDemoApplicationConstants.MONEY;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.L;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XL;

/** The building blocks introduced in phase 13, with invented sample data: the visual test bench for the new look. */
final class FoundationsGallery {

    private FoundationsGallery() {
    }

    static Node build() {
        PageHeader header = new PageHeader("Page title", "A muted subtitle that says what this page shows");
        header.actions().addAll(new ButtonGroup(new Button("<"), new Button(">")), new Button("Configure"));
        return new VBox(L, header, figures(), rowsAndForm(), states());
    }

    private static Node figures() {
        Figure income = new Figure("Income", "23,242", ".37");
        income.setTrailing(new DeltaChip("+21%", Tone.SUCCESS));
        Figure expenses = new Figure("Expenses", "4,597", ".55");
        expenses.setTrailing(new DeltaChip("-0.7%", Tone.WARNING));
        Figure plain = new Figure("Documents", "52");
        HBox row = new HBox(XL, income, expenses, plain);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private static Node rowsAndForm() {
        KeyValueRows rows = new KeyValueRows()
                .add("Statements", "5", "all reconciled")
                .add("Covered periods", "Jan 2026 to May 2026")
                .add("Balance", new AmountLabel(new BigDecimal("1234.50"), MONEY), "last statement")
                .add("Gaps", new HBox(S, new StatusDot(Tone.SUCCESS), new Label("None")), null);
        TextField valid = new TextField("Salary");
        TextField invalid = new TextField("abc");
        FormRow ok = new FormRow("Concept", valid, "A short name for the entry");
        FormRow failed = new FormRow("Amount", invalid, "Digits only");
        failed.setError("Enter a number such as 1250.00");
        VBox form = new VBox(S, ok, failed);
        HBox columns = new HBox(XL, new Section("Account summary", rows), new Section("Form", form));
        HBox.setHgrow(columns.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(columns.getChildren().get(1), Priority.ALWAYS);
        return columns;
    }

    private static Node states() {
        StatefulPane loading = new StatefulPane(new Label("Real content"));
        loading.showLoading();
        StatefulPane empty = new StatefulPane(new Label("Real content"));
        empty.showEmpty("No statements for 2026 yet", "Drop PDF files here or use Import files.");
        StatefulPane error = new StatefulPane(new Label("Real content"));
        error.showError("The statements could not be loaded.");
        FlowPane panes = new FlowPane(XL, XL, section("Loading", loading), section("Empty", empty),
                section("Error", error), section("Placeholder lines", new LoadingRow(3)));
        return panes;
    }

    private static Node section(String title, Node content) {
        VBox box = new VBox(S, new Section(title, content));
        box.setPrefWidth(260);
        return box;
    }
}
